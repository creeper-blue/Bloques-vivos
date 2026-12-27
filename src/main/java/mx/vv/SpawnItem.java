package mx.vv;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Item que coloca un vehiculo o un bichito. */
public class SpawnItem extends Item {
	private final Supplier<EntityType<?>> type;

	public SpawnItem(Properties props, Supplier<EntityType<?>> type) {
		super(props);
		this.type = type;
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		if (!(ctx.getLevel() instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
		BlockPos p = ctx.getClickedPos().relative(ctx.getClickedFace());
		Entity e = type.get().create(sl, EntitySpawnReason.SPAWN_ITEM_USE);
		if (e == null) return InteractionResult.FAIL;
		float yaw = ctx.getPlayer() != null ? ctx.getPlayer().getYRot() + 180f : 0f;
		e.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, yaw, 0f);
		sl.addFreshEntity(e);
		if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
		return InteractionResult.SUCCESS;
	}
}
