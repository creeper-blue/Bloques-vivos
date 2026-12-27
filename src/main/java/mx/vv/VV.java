package mx.vv;

import java.util.function.Supplier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Item;

public class VV implements ModInitializer {
	public static final String ID = "vv";

	private static Identifier id(String p) { return Identifier.fromNamespaceAndPath(ID, p); }

	private static <T extends Mob> EntityType<T> entity(String name, EntityType.EntityFactory<T> f, float w, float h, double hp) {
		return entity(name, f, w, h, hp, false);
	}

	private static <T extends Mob> EntityType<T> entity(String name, EntityType.EntityFactory<T> f, float w, float h, double hp, boolean car) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id(name));
		EntityType<T> t = FabricEntityType.Builder.createMob(f, MobCategory.MISC,
				b -> b.defaultAttributes(() -> Mob.createMobAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.STEP_HEIGHT, car ? 1.1 : 0.6)))
				.sized(w, h).clientTrackingRange(10).passengerAttachments(new Vec3(0, car ? h * 0.35 : 0, car ? 0.4 : 0)).build(key);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, t);
	}

	private static Item item(String name, Supplier<EntityType<?>> t) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new SpawnItem(new Item.Properties().setId(key).stacksTo(1), t));
	}

	public static final EntityType<BichitoEntity> BICHITO = entity("bichito", BichitoEntity::new, 0.4f, 0.3f, 8);
	public static final EntityType<LivingBlockEntity> LIVING_BLOCK = entity("bloque_vivo", LivingBlockEntity::new, 0.98f, 0.98f, 10);

	public static final Item BICHITO_ITEM = item("bichito", () -> BICHITO);

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(c -> {
			c.accept(BICHITO_ITEM);
		});
	}
}
