package com.dysh.ironandwyrm.weapon;

import com.dysh.ironandwyrm.entity.projectile.PlasmaBoltEntity;
import com.dysh.ironandwyrm.entity.projectile.RocketEntity;
import com.dysh.ironandwyrm.network.packet.WeaponFiredPacket;
import com.dysh.ironandwyrm.weapon.ballistics.BallisticsMath;
import com.dysh.ironandwyrm.weapon.ballistics.HitscanBallistics;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class AbstractFirearmItem extends Item implements GeoItem {
    public static final String NBT_AMMO = "AmmoCount";
    public static final String NBT_FIRE_MODE = "FireMode";
    public static final String NBT_RELOAD_TICKS = "ReloadTicks";
    public static final String NBT_LAST_SHOT_TIME = "LastShotTime";

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation FIRE_ANIM = RawAnimation.begin().thenPlay("fire");
    private static final RawAnimation RELOAD_ANIM = RawAnimation.begin().thenPlay("reload");

    // Server-side per-player cooldown map so hot-swapping two guns cannot bypass fire rate
    private static final Map<UUID, Long> PLAYER_LAST_SHOT = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> PLAYER_LAST_COOLDOWN = new ConcurrentHashMap<>();

    // Decoupled client renderer hook (registered only in IronAndWyrmClient, zero client imports here!)
    private static BiConsumer<String, Consumer<Object>> clientRendererFactory = (group, consumer) -> {};

    private final FirearmProperties properties;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Supplier<Object> renderProvider = GeoItem.makeRenderer(this);

    public AbstractFirearmItem(FirearmProperties properties, Settings settings) {
        super(settings.maxCount(1));
        this.properties = properties;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    public static void setClientRendererFactory(BiConsumer<String, Consumer<Object>> factory) {
        clientRendererFactory = factory;
    }

    public static void clearPlayerCooldown(UUID playerId) {
        PLAYER_LAST_SHOT.remove(playerId);
        PLAYER_LAST_COOLDOWN.remove(playerId);
    }

    public FirearmProperties getProperties() {
        return properties;
    }

    public static int getAmmo(ItemStack stack, FirearmProperties props) {
        NbtCompound nbt = stack.getNbt();
        if (nbt == null || !nbt.contains(NBT_AMMO)) {
            return props.magazineSize();
        }
        return Math.max(0, Math.min(props.magazineSize(), nbt.getInt(NBT_AMMO)));
    }

    public static void setAmmo(ItemStack stack, int count, FirearmProperties props) {
        stack.getOrCreateNbt().putInt(NBT_AMMO, Math.max(0, Math.min(props.magazineSize(), count)));
    }

    public static FireMode getFireMode(ItemStack stack, FirearmProperties props) {
        NbtCompound nbt = stack.getNbt();
        if (nbt == null || !nbt.contains(NBT_FIRE_MODE)) {
            return props.defaultFireMode();
        }
        FireMode mode = FireMode.fromId(nbt.getString(NBT_FIRE_MODE));
        return props.fireModes().contains(mode) ? mode : props.defaultFireMode();
    }

    public static void setFireMode(ItemStack stack, FireMode mode) {
        stack.getOrCreateNbt().putString(NBT_FIRE_MODE, mode.getId());
    }

    public static int getReloadTicks(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null ? nbt.getInt(NBT_RELOAD_TICKS) : 0;
    }

    public static void setReloadTicks(ItemStack stack, int ticks) {
        stack.getOrCreateNbt().putInt(NBT_RELOAD_TICKS, Math.max(0, ticks));
    }

    public static int countReserveAmmo(PlayerInventory inv, AmmoType ammoType) {
        Item target = Registries.ITEM.get(ammoType.getItemId());
        if (target == net.minecraft.item.Items.AIR) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < inv.main.size(); i++) {
            ItemStack s = inv.main.get(i);
            if (!s.isEmpty() && s.isOf(target)) {
                total += s.getCount();
            }
        }
        ItemStack offhand = inv.offHand.get(0);
        if (!offhand.isEmpty() && offhand.isOf(target)) {
            total += offhand.getCount();
        }
        return total;
    }

    private static int consumeReserveAmmo(PlayerInventory inv, AmmoType ammoType, int needed) {
        Item target = Registries.ITEM.get(ammoType.getItemId());
        if (target == net.minecraft.item.Items.AIR) {
            return 0;
        }
        int taken = 0;
        for (int i = 0; i < inv.main.size() && taken < needed; i++) {
            ItemStack s = inv.main.get(i);
            if (!s.isEmpty() && s.isOf(target)) {
                int take = Math.min(needed - taken, s.getCount());
                s.decrement(take);
                taken += take;
            }
        }
        if (taken < needed) {
            ItemStack offhand = inv.offHand.get(0);
            if (!offhand.isEmpty() && offhand.isOf(target)) {
                int take = Math.min(needed - taken, offhand.getCount());
                offhand.decrement(take);
                taken += take;
            }
        }
        return taken;
    }

    public void cycleFireMode(ServerPlayerEntity player, ItemStack stack) {
        List<FireMode> modes = properties.fireModes();
        if (modes.size() <= 1) {
            return;
        }
        FireMode current = getFireMode(stack, properties);
        int nextIdx = (modes.indexOf(current) + 1) % modes.size();
        FireMode next = modes.get(nextIdx);
        setFireMode(stack, next);
        player.sendMessage(Text.translatable("message.iron_and_wyrm.fire_mode",
            Text.translatable(next.getTranslationKey())).formatted(Formatting.YELLOW), true);
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.UI_BUTTON_CLICK.value(),
            SoundCategory.PLAYERS, 0.5f, 1.4f);
    }

    public void startReload(ServerPlayerEntity player, ItemStack stack) {
        if (getReloadTicks(stack) > 0) {
            return;
        }
        int current = getAmmo(stack, properties);
        if (current >= properties.magazineSize()) {
            return;
        }
        if (!player.getAbilities().creativeMode && countReserveAmmo(player.getInventory(), properties.ammoType()) <= 0) {
            player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_DISPENSER_FAIL,
                SoundCategory.PLAYERS, 0.5f, 1.3f);
            return;
        }
        setReloadTicks(stack, properties.reloadTicks());
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_IRON,
            SoundCategory.PLAYERS, 0.7f, 0.9f);
        if (player.getWorld() instanceof ServerWorld sw) {
            triggerAnim(player, GeoItem.getOrAssignId(stack, sw), "main", "reload");
        }
    }

    public void tryFire(ServerPlayerEntity player, ItemStack stack, boolean aiming) {
        if (!(player.getWorld() instanceof ServerWorld world)) {
            return;
        }
        if (getReloadTicks(stack) > 0) {
            return;
        }
        long now = world.getTime();
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains(NBT_LAST_SHOT_TIME)) {
            long lastStack = nbt.getLong(NBT_LAST_SHOT_TIME);
            if (now >= lastStack && now - lastStack < properties.fireRateTicks()) {
                return;
            }
        }
        long lastPlayer = PLAYER_LAST_SHOT.getOrDefault(player.getUuid(), Long.MIN_VALUE);
        int prevCooldown = Math.max(0, PLAYER_LAST_COOLDOWN.getOrDefault(player.getUuid(), 0));
        if (lastPlayer != Long.MIN_VALUE && now >= lastPlayer && now - lastPlayer < prevCooldown) {
            return;
        }

        int ammo = getAmmo(stack, properties);
        if (ammo <= 0) {
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_DISPENSER_FAIL,
                SoundCategory.PLAYERS, 0.55f, 1.6f);
            startReload(player, stack);
            return;
        }

        Vec3d eyePos = player.getEyePos();
        Vec3d rawLook = player.getRotationVec(1.0f);
        if (!Double.isFinite(rawLook.x) || !Double.isFinite(rawLook.y) || !Double.isFinite(rawLook.z) || rawLook.lengthSquared() < 1e-6) {
            return;
        }

        stack.getOrCreateNbt().putLong(NBT_LAST_SHOT_TIME, now);
        PLAYER_LAST_SHOT.put(player.getUuid(), now);
        PLAYER_LAST_COOLDOWN.put(player.getUuid(), properties.fireRateTicks());
        if (!player.getAbilities().creativeMode) {
            setAmmo(stack, ammo - 1, properties);
        }

        Vec3d look = rawLook.normalize();
        Vec3d desiredMuzzle = eyePos.add(look.multiply(0.75)).subtract(0, 0.1, 0);
        // Prevent muzzle clipping through 1-block-thick walls or overshooting point-blank targets
        BlockHitResult wallCheck = HitscanBallistics.raycastBlocks(world, eyePos, desiredMuzzle, player);
        boolean pointBlankEntity = !world.getOtherEntities(player, new net.minecraft.util.math.Box(eyePos, desiredMuzzle).expand(0.2), e ->
            !e.isSpectator() && e.isAlive() && e.canHit()
                && (e instanceof net.minecraft.entity.LivingEntity || e instanceof com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart)
        ).isEmpty();
        Vec3d muzzle = (wallCheck.getType() == HitResult.Type.BLOCK || pointBlankEntity) ? eyePos : desiredMuzzle;

        boolean anyHit = false;
        boolean anyCrit = false;

        switch (properties.ballisticsType()) {
            case HITSCAN -> {
                float spread = aiming ? properties.adsSpreadDegrees() : properties.hipSpreadDegrees();
                float totalPen = Math.min(1.0f, Math.max(properties.armorPenetration(), properties.ammoType().getArmorPenBonus()));
                for (int p = 0; p < properties.pellets(); p++) {
                    double[] spreadDir = BallisticsMath.applySpread(
                        look.x, look.y, look.z,
                        spread,
                        world.random.nextDouble(),
                        world.random.nextDouble()
                    );
                    HitscanBallistics.ShotResult res = HitscanBallistics.fire(world, new HitscanBallistics.ShotRequest(
                        muzzle,
                        new Vec3d(spreadDir[0], spreadDir[1], spreadDir[2]),
                        player,
                        properties.damage(),
                        properties.effectiveRange(),
                        properties.maxRange(),
                        totalPen,
                        properties.headshotMultiplier(),
                        properties.ammoType().getDragonBonus(),
                        properties.pierceCount(),
                        properties.tracerColor()
                    ));
                    if (res.hitEntity()) anyHit = true;
                    if (res.criticalHit()) anyCrit = true;
                }
            }
            case ROCKET -> {
                RocketEntity rocket = new RocketEntity(world, player, properties.damage(), properties.ammoType().getDragonBonus());
                rocket.setPosition(muzzle.x, muzzle.y, muzzle.z);
                rocket.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, 2.35f, 0.5f);
                world.spawnEntity(rocket);
            }
            case PLASMA -> {
                PlasmaBoltEntity bolt = new PlasmaBoltEntity(world, player, properties.damage(), properties.ammoType().getDragonBonus());
                bolt.setPosition(muzzle.x, muzzle.y, muzzle.z);
                bolt.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, 2.8f, 0.4f);
                world.spawnEntity(bolt);
            }
        }

        playFireSound(world, player);
        triggerAnim(player, GeoItem.getOrAssignId(stack, world), "main", "fire");

        float recoilScale = aiming ? 0.6f : 1.0f;
        float yawKick = (world.random.nextFloat() * 2.0f - 1.0f) * properties.recoilYaw() * recoilScale;
        ServerPlayNetworking.send(player, new WeaponFiredPacket(
            properties.recoilPitch() * recoilScale,
            yawKick,
            anyHit,
            anyCrit
        ));

        if (!player.getAbilities().creativeMode && getAmmo(stack, properties) == 0) {
            startReload(player, stack);
        }
    }

    private void playFireSound(ServerWorld world, ServerPlayerEntity player) {
        SoundEvent sound = switch (properties.tier()) {
            case 1 -> SoundEvents.ENTITY_GENERIC_EXPLODE;
            case 2 -> SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST;
            case 3 -> properties.ballisticsType() == BallisticsType.ROCKET
                ? SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH
                : SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST;
            default -> properties.ballisticsType() == BallisticsType.PLASMA
                ? SoundEvents.ENTITY_EVOKER_CAST_SPELL
                : SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT;
        };
        float pitch = switch (properties.tier()) {
            case 1 -> 0.9f + world.random.nextFloat() * 0.15f;
            case 2 -> 1.25f + world.random.nextFloat() * 0.15f;
            case 3 -> 1.45f + world.random.nextFloat() * 0.2f;
            default -> 1.3f + world.random.nextFloat() * 0.2f;
        };
        float volume = properties.tier() == 1 ? 0.85f : 0.7f;
        world.playSound(null, player.getBlockPos(), sound, SoundCategory.PLAYERS, volume, pitch);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isClient || !(entity instanceof ServerPlayerEntity player)) {
            return;
        }
        int reload = getReloadTicks(stack);
        if (reload <= 0) {
            return;
        }
        if (!selected && player.getOffHandStack() != stack) {
            setReloadTicks(stack, 0);
            return;
        }
        reload--;
        if (reload <= 0) {
            setReloadTicks(stack, 0);
            if (player.getAbilities().creativeMode) {
                setAmmo(stack, properties.magazineSize(), properties);
            } else {
                int needed = properties.magazineSize() - getAmmo(stack, properties);
                int taken = consumeReserveAmmo(player.getInventory(), properties.ammoType(), needed);
                setAmmo(stack, getAmmo(stack, properties) + taken, properties);
            }
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE,
                SoundCategory.PLAYERS, 0.7f, 1.45f);
        } else {
            setReloadTicks(stack, reload);
        }
    }

    @Override
    public boolean canMine(BlockState state, World world, BlockPos pos, PlayerEntity miner) {
        return false;
    }

    @Override
    public boolean allowNbtUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.iron_and_wyrm.tier", properties.tier()).formatted(Formatting.GOLD));
        tooltip.add(Text.translatable("tooltip.iron_and_wyrm.ammo",
            getAmmo(stack, properties), properties.magazineSize(),
            Text.translatable(properties.ammoType().getTranslationKey())).formatted(Formatting.AQUA));
        String dmgStr = properties.pellets() > 1
            ? String.format("%.1f x%d", properties.damage(), properties.pellets())
            : String.format("%.1f", properties.damage());
        tooltip.add(Text.translatable("tooltip.iron_and_wyrm.damage", dmgStr).formatted(Formatting.GRAY));
        float effectivePen = Math.min(1.0f, Math.max(properties.armorPenetration(), properties.ammoType().getArmorPenBonus()));
        tooltip.add(Text.translatable("tooltip.iron_and_wyrm.armor_pen",
            Math.round(effectivePen * 100))
            .formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.iron_and_wyrm.mode",
            Text.translatable(getFireMode(stack, properties).getTranslationKey())).formatted(Formatting.YELLOW));
    }

    @Override
    public void createRenderer(Consumer<Object> consumer) {
        clientRendererFactory.accept(properties.modelGroup(), consumer);
    }

    @Override
    public Supplier<Object> getRenderProvider() {
        return renderProvider;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 2, state -> PlayState.CONTINUE)
            .triggerableAnim("fire", FIRE_ANIM)
            .triggerableAnim("reload", RELOAD_ANIM)
            .triggerableAnim("idle", IDLE_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
