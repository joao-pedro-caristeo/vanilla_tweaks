package com.vanillatweaks.fabric;
import java.util.*;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.datafixers.util.Either;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public final class Events {
    public static class Cancelable {private boolean canceled; public void setCanceled(boolean value){canceled=value;} public boolean isCanceled(){return canceled;}}
    public static class EntityEvent extends Cancelable {private final Entity entity; public EntityEvent(Entity e){entity=e;} public Entity getEntity(){return entity;}}
    public static class LivingEvent extends Cancelable {private final LivingEntity entity; public LivingEvent(LivingEntity e){entity=e;} public LivingEntity getEntity(){return entity;}}
    public static class PlayerBase extends Cancelable {private final Player entity; public PlayerBase(Player e){entity=e;} public Player getEntity(){return entity;}}
    public static final class EntityTickEvent {public static final class Post extends EntityEvent {public Post(Entity e){super(e);}}}
    public static final class PlayerTickEvent {public static final class Post extends PlayerBase {public Post(Player e){super(e);}}}
    public static final class ServerTickEvent {public record Post(MinecraftServer getServer){} }
    public static final class LivingEquipmentChangeEvent extends LivingEvent {public LivingEquipmentChangeEvent(LivingEntity e){super(e);}}
    public static final class LivingDeathEvent extends LivingEvent {public LivingDeathEvent(LivingEntity e){super(e);}}
    public static final class LivingChangeTargetEvent extends LivingEvent{
        private final LivingEntity target; public LivingChangeTargetEvent(LivingEntity e,LivingEntity target){super(e);this.target=target;}
        public LivingEntity getNewAboutToBeSetTarget(){return target;}}
    public static class EntityJoinLevelEvent extends EntityEvent{
        private final Level level;private final boolean loaded;
        public EntityJoinLevelEvent(Entity e,Level level,boolean loaded){super(e);this.level=level;this.loaded=loaded;}
        public Level getLevel(){return level;}public boolean loadedFromDisk(){return loaded;}}
    public static class EntityLeaveLevelEvent extends EntityEvent{
        private final Level level;public EntityLeaveLevelEvent(Entity e,Level level){super(e);this.level=level;}public Level getLevel(){return level;}}
    public static final class AdvancementEvent {public static class AdvancementEarnEvent extends PlayerBase{
        private final AdvancementHolder advancement;public AdvancementEarnEvent(Player e,AdvancementHolder a){super(e);advancement=a;}public AdvancementHolder getAdvancement(){return advancement;}}}
    public static final class PlayerEvent {
        public static class BreakSpeed extends PlayerBase {
            private final BlockState state;private final BlockPos pos;private float speed;
            public BreakSpeed(Player p,BlockState state,BlockPos pos,float speed){super(p);this.state=state;this.pos=pos;this.speed=speed;}
            public BlockState getState(){return state;}public Optional<BlockPos> getPosition(){return Optional.ofNullable(pos);}
            public float getNewSpeed(){return speed;}public void setNewSpeed(float speed){this.speed=speed;}
        }
        public static class PlayerLoggedInEvent extends PlayerBase {public PlayerLoggedInEvent(Player p){super(p);}}
        public static class PlayerLoggedOutEvent extends PlayerBase {public PlayerLoggedOutEvent(Player p){super(p);}}
        public static class PlayerRespawnEvent extends PlayerBase {public PlayerRespawnEvent(Player p){super(p);}}
        public static class PlayerChangedDimensionEvent extends PlayerBase {private final ResourceKey<Level> to;public PlayerChangedDimensionEvent(Player p,ResourceKey<Level> to){super(p);this.to=to;}public ResourceKey<Level> getTo(){return to;}}
    }
    public static final class PlayerXpEvent {public static class PickupXp extends PlayerBase{
        private final ExperienceOrb orb;public PickupXp(Player p,ExperienceOrb orb){super(p);this.orb=orb;}public ExperienceOrb getOrb(){return orb;}}}
    public static final class BlockEvent {
        public static final class BreakEvent extends Cancelable {
            private final Player player;private final LevelAccessor level;private final BlockPos pos;private final BlockState state;
            public BreakEvent(Player p,LevelAccessor l,BlockPos pos,BlockState state){player=p;level=l;this.pos=pos;this.state=state;}
            public Player getPlayer(){return player;}public LevelAccessor getLevel(){return level;}public BlockPos getPos(){return pos;}public BlockState getState(){return state;}
        }
        public static class FarmlandTrampleEvent extends EntityEvent{public FarmlandTrampleEvent(Entity e){super(e);}}
    }
    public static class BlockDropsEvent {
        private final ServerLevel level; private final Entity breaker; private final BlockPos pos; private final BlockState state;private final BlockEntity be;private final ItemStack tool;private final List<ItemEntity> drops;private int xp;
        public BlockDropsEvent(ServerLevel l,Entity breaker,BlockPos pos,BlockState state,BlockEntity be,ItemStack tool,List<ItemEntity> drops,int xp){level=l;this.breaker=breaker;this.pos=pos;this.state=state;this.be=be;this.tool=tool;this.drops=drops;this.xp=xp;}
        public ServerLevel getLevel(){return level;} public Entity getBreaker(){return breaker;}public BlockPos getPos(){return pos;}
        public BlockState getState(){return state;}public BlockEntity getBlockEntity(){return be;}public ItemStack getTool(){return tool;}
        public List<ItemEntity> getDrops(){return drops;}public void setDroppedExperience(int xp){this.xp=xp;}public int getDroppedExperience(){return xp;}
    }
    public static final class PlayerInteractEvent {
        public static class RightClickBlock extends PlayerBase{
            private final Level level;private final BlockPos pos;private final InteractionHand hand;
            public RightClickBlock(Player p,Level l,BlockPos pos,InteractionHand hand){super(p);level=l;this.pos=pos;this.hand=hand;}
            public Level getLevel(){return level;}public BlockPos getPos(){return pos;}public InteractionHand getHand(){return hand;}
        }
        public static class LeftClickBlock extends PlayerBase{
            public enum Action {START,STOP,ABORT}
            private final BlockPos pos;private final Action action;
            public LeftClickBlock(Player p,BlockPos pos,Action action){super(p);this.pos=pos;this.action=action;}
            public BlockPos getPos(){return pos;}public Action getAction(){return action;}
        }
    }
    public static final class LivingSwapItemsEvent {public static class Hands extends LivingEvent{public Hands(LivingEntity e){super(e);}}}
    public static final class LivingEntityUseItemEvent{public static class Start extends LivingEvent{
        private final ItemStack item;public Start(LivingEntity e,ItemStack item){super(e);this.item=item;}public ItemStack getItem(){return item;}}}
    public static class LivingIncomingDamageEvent extends LivingEvent{
        private final DamageSource source;private float amount;
        public LivingIncomingDamageEvent(LivingEntity e,DamageSource source,float amount){super(e);this.source=source;this.amount=amount;}
        public DamageSource getSource(){return source;}public float getAmount(){return amount;}public void setAmount(float amount){this.amount=amount;}
    }
    public static class LivingKnockBackEvent extends LivingEvent{
        private float strength;public LivingKnockBackEvent(LivingEntity e,float strength){super(e);this.strength=strength;}
        public float getStrength(){return strength;}public void setStrength(float value){strength=value;}}
    public static class LivingShieldBlockEvent extends LivingEvent{
        private final DamageSource source;private final boolean blocked;private float shieldDamage;
        public LivingShieldBlockEvent(LivingEntity e,DamageSource s,boolean blocked,float damage){super(e);source=s;this.blocked=blocked;shieldDamage=damage;}
        public DamageSource getDamageSource(){return source;}public boolean getBlocked(){return blocked;}public boolean getOriginalBlock(){return blocked;}
        public float shieldDamage(){return shieldDamage;}public void setShieldDamage(float value){shieldDamage=value;}}
    public static final class EntityTeleportEvent{
        public record EnderPearl(ServerPlayer getPlayer,ThrownEnderpearl getPearlEntity,double getTargetX,double getTargetY,double getTargetZ){}
    }
    public static class LivingDropsEvent extends LivingEvent {
        private final Collection<ItemEntity> drops;
        public LivingDropsEvent(LivingEntity e,Collection<ItemEntity> drops){super(e);this.drops=drops;}
        public Collection<ItemEntity> getDrops(){return drops;}}
    public static class LivingExperienceDropEvent extends LivingEvent {
        private int dropped;
        public LivingExperienceDropEvent(LivingEntity e,int dropped){super(e);this.dropped=dropped;}
        public int getDroppedExperience(){return dropped;}public void setDroppedExperience(int xp){dropped=xp;}}
    public static class FinalizeSpawnEvent extends LivingEvent {
        private final Either<BlockEntity,Entity> spawner;
        public FinalizeSpawnEvent(LivingEntity e,Either<BlockEntity,Entity> spawner){super(e);this.spawner=spawner;}
        public Either<BlockEntity,Entity> getSpawner(){return spawner;}}
    public static final class MobEffectEvent {
        public static class Applicable extends LivingEvent{private final MobEffectInstance effect;public Applicable(LivingEntity e,MobEffectInstance f){super(e);effect=f;}public MobEffectInstance getEffectInstance(){return effect;}}
        public static class Added extends LivingEvent{private final MobEffectInstance effect;public Added(LivingEntity e,MobEffectInstance f){super(e);effect=f;}public MobEffectInstance getEffectInstance(){return effect;}}
    }
    public record ItemTooltipEvent(Player getEntity,ItemStack getItemStack,List<Component> getToolTip){}
    public record RegisterCommandsEvent(CommandDispatcher<CommandSourceStack> getDispatcher){}
    public static final class ClientTickEvent { public record Post() {} }
    public static final class ViewportEvent { public static class ComputeFov { private double fov; public ComputeFov(double fov){this.fov=fov;} public double getFOV(){return fov;} public void setFOV(double fov){this.fov=fov;} } }
    public static final class InputEvent { public static class MouseScrollingEvent extends Cancelable { private final double delta; public MouseScrollingEvent(double delta){this.delta=delta;} public double getScrollDeltaY(){return delta;} } }
    public static final class RenderGuiLayerEvent { public static class Pre extends Cancelable { public net.minecraft.resources.Identifier getName(){return net.minecraft.resources.Identifier.withDefaultNamespace("crosshair");} } }
    public static final class RegisterKeyMappingsEvent { public void register(net.minecraft.client.KeyMapping key){net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(key);} }
    private Events(){}
}
