package net.furrykrampus.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Мохнатый крампус: большой (около 2x2 блока), мохнатый, с кривой улыбкой, красными глазами,
 * рожками и ушками, на коротких ножках. Медленный, бьёт в ближнем бою как разоритель
 * и накладывает заморозку. Может возить на себе до двух зловещих эльфов (мод Sinister Elf).
 */
public class FurryKrampus extends Monster {
    /** Урон удара. 12.0 = 6 сердец, как у разорителя (на сложности «Тяжёлая» больше, как от любого моба). */
    public static final double ATTACK_DAMAGE = 12.0D;
    /** Здоровье: как у разорителя. */
    public static final double MAX_HEALTH = 100.0D;
    /** Высота, на которую крампус шагает без прыжка (обычный моб 0.6, лошадь 1.0). */
    public static final double STEP_HEIGHT = 1.0D;
    /** Скорость ходьбы: медленная (зомби 0.23, разоритель 0.3). */
    public static final double MOVEMENT_SPEED = 0.20D;

    /** Заморозка после удара (в тиках «замерзания»; 140 = порог, дальше идут замерзание и урон от холода). */
    public static final int FREEZE_TICKS = 260;
    /** Замедление после удара. 100 тиков = 5 секунд. */
    public static final int SLOWNESS_TICKS = 100;

    /** Сколько эльфов крампус может везти. */
    public static final int MAX_ELVES = 2;
    /** Как часто (в тиках) крампус ищет эльфов поблизости, чтобы взять на спину. */
    public static final int PICKUP_INTERVAL = 20;
    /** В каком радиусе (в блоках) эльфы запрыгивают на крампуса. */
    public static final double PICKUP_RADIUS = 5.0D;

    /** Эльф из мода Sinister Elf: ищем по id из реестра, так что мод от него не зависит. */
    private static final String ELF_NAMESPACE = "sinister_elf";
    private static final String ELF_PATH = "sinister_elf";

    public FurryKrampus(EntityType<? extends FurryKrampus> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D)
                // Высокий шаг: слои снега (до 0.875) и полублоки проходит без прыжков и застреваний.
                .add(Attributes.STEP_HEIGHT, STEP_HEIGHT)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE);
    }

    @Override
    protected void registerGoals() {
        // Ближний бой: медленно идёт к цели и бьёт лапой.
        this.goalSelector.addGoal(1, new ChargeAttackGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.4D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        // Как разоритель: нападает ещё на жителей и железных големов.
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                this, LivingEntity.class, 10, true, false,
                (entity, level) -> isEntity(entity, "minecraft", "villager", "wandering_trader", "iron_golem")));
    }

    /** Сравнение по id из реестра: не зависит от переименований полей в EntityType. */
    private static boolean isEntity(Entity entity, String namespace, String... paths) {
        if (entity == null) {
            return false;
        }
        Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (key == null || !namespace.equals(key.getNamespace())) {
            return false;
        }
        for (String path : paths) {
            if (path.equals(key.getPath())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isElf(Entity entity) {
        return isEntity(entity, ELF_NAMESPACE, ELF_PATH);
    }

    /** Удар: урон как у разорителя плюс заморозка и замедление. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOWNESS_TICKS, 0));
            if (living.canFreeze()) {
                living.setTicksFrozen(Math.max(living.getTicksFrozen(), FREEZE_TICKS));
            }
            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    living.getX(), living.getY() + 1.0D, living.getZ(),
                    14, 0.3D, 0.5D, 0.3D, 0.05D);
        }
        return hit;
    }

    /**
     * Эльфы на спине не рулят крампусом: у моба-пассажира по умолчанию навигацией и движением
     * управляет он, и крампус перенимал повадки эльфа (пятился от игрока). Рулит всегда сам крампус.
     */
    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    /** Свои не ранят своих: стрелы эльфов не наносят крампусу урона, не поджигают и не злят его. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (isElf(source.getEntity())) {
            this.setRemainingFireTicks(0);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    /** Возить можно только эльфов, и не больше {@link #MAX_ELVES}. */
    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < MAX_ELVES && isElf(passenger);
    }

    /** Эльфы, которые оказались рядом и ещё ни на ком не едут, запрыгивают крампусу на спину. */
    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel) || !this.isAlive()) {
            return;
        }
        if (this.tickCount % PICKUP_INTERVAL != 0 || this.getPassengers().size() >= MAX_ELVES) {
            return;
        }
        AABB area = this.getBoundingBox().inflate(PICKUP_RADIUS);
        for (LivingEntity other : serverLevel.getEntitiesOfClass(LivingEntity.class, area)) {
            if (this.getPassengers().size() >= MAX_ELVES) {
                break;
            }
            if (isElf(other) && other.isAlive() && !other.isPassenger()) {
                other.startRiding(this);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    /**
     * Обычная ближняя атака, но если путь к цели не строится (например, глубокие слои снега, которые
     * поиск пути считает стеной), крампус просто идёт по прямой: высокий шаг переберётся через снег.
     */
    static class ChargeAttackGoal extends MeleeAttackGoal {
        private final FurryKrampus krampus;
        private final double speed;

        ChargeAttackGoal(FurryKrampus krampus, double speed) {
            super(krampus, speed, true);
            this.krampus = krampus;
            this.speed = speed;
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.krampus.getTarget();
            if (target != null && this.krampus.getNavigation().isDone()
                    && this.krampus.distanceToSqr(target) > 4.0D) {
                this.krampus.getMoveControl().setWantedPosition(
                        target.getX(), target.getY(), target.getZ(), this.speed);
            }
        }
    }
}
