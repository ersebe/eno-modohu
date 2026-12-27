package de.eno;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(EnoMod.MODID)
public final class EnoMod {
    public static final String MODID = "eno";
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<EntityType<EnoEntity>> ENO = ENTITIES.register("eno",
            () -> EntityType.Builder.of(EnoEntity::new, MobCategory.CREATURE).sized(0.5F, 1.3F).build(ENTITIES.key("eno")));
    public static final RegistryObject<Item> SOCKE = ITEMS.register("socke",
            () -> new Item(new Item.Properties().setId(ITEMS.key("socke"))));
    public static final RegistryObject<Item> EI = ITEMS.register("eno_spawn_egg",
            () -> new SpawnEggItem(new Item.Properties().setId(ITEMS.key("eno_spawn_egg")).spawnEgg(ENO.get())));

    public EnoMod(FMLJavaModLoadingContext context) {
        var bus = context.getModBusGroup();
        ENTITIES.register(bus);
        ITEMS.register(bus);
    }

    @Mod.EventBusSubscriber(modid = MODID)
    public static class Ereignisse {
        @SubscribeEvent
        public static void attribute(EntityAttributeCreationEvent e) {
            e.put(ENO.get(), EnoEntity.attribute().build());
        }

        @SubscribeEvent
        public static void tabs(BuildCreativeModeTabContentsEvent e) {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) e.accept(EI);
            if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) e.accept(SOCKE);
        }
    }
}
