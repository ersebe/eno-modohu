package de.eno;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EnoEntity extends PathfinderMob {
    private final SimpleContainer hosen = new SimpleContainer(9);
    private int pause;

    public EnoEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attribute() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 16F));
    }

    @Override
    protected void customServerAiStep(ServerLevel welt) {
        List<ItemEntity> socken = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(32),
                e -> e.getItem().is(EnoMod.SOCKE.get()));
        if (!socken.isEmpty()) {
            ItemEntity socke = socken.get(0);
            if (distanceTo(socke) > 1.5F) {
                getNavigation().moveTo(socke, 1.4);
                return;
            }
            socke.discard();
            zurueckgeben(welt);
            pause = 300;
            return;
        }
        if (pause > 0) { pause--; return; }

        Player p = level().getNearestPlayer(this, 64);
        if (p == null || p.isSpectator()) return;
        if (distanceTo(p) > 20) { teleportTo(p.getX() + 1, p.getY(), p.getZ() + 1); return; }
        if (distanceTo(p) > 1.6F) {
            if (tickCount % 10 == 0) getNavigation().moveTo(p, 1.2);
            return;
        }
        ItemStack hose = p.getItemBySlot(EquipmentSlot.LEGS);
        if (!hose.isEmpty() && hosen.canAddItem(hose)) {
            hosen.addItem(hose.copy());
            p.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
        }
        if (tickCount % 80 == 0) {
            if (p instanceof ServerPlayer sp) sp.sendSystemMessage(Component.literal("<Eno> Ich bin kein Bel\u00e4stiger!"));
            playSound(SoundEvents.VILLAGER_AMBIENT, 1F, 1F);
            p.push((random.nextDouble() - 0.5) * 0.6, 0.2, (random.nextDouble() - 0.5) * 0.6);
            if (p instanceof ServerPlayer sp) sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
    }

    private void zurueckgeben(ServerLevel welt) {
        for (ItemStack hose : hosen.removeAllItems()) spawnAtLocation(welt, hose);
    }

    @Override
    public boolean hurtServer(ServerLevel welt, DamageSource quelle, float menge) {
        return quelle.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(welt, quelle, menge);
    }

    @Override
    public void die(DamageSource quelle) {
        if (level() instanceof ServerLevel welt) zurueckgeben(welt);
        super.die(quelle);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput daten) {
        super.addAdditionalSaveData(daten);
        ValueOutput.TypedOutputList<ItemStack> liste = daten.list("Hosen", ItemStack.CODEC);
        for (int i = 0; i < hosen.getContainerSize(); i++) {
            if (!hosen.getItem(i).isEmpty()) liste.add(hosen.getItem(i));
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput daten) {
        super.readAdditionalSaveData(daten);
        for (ItemStack hose : daten.listOrEmpty("Hosen", ItemStack.CODEC)) hosen.addItem(hose);
    }
}
