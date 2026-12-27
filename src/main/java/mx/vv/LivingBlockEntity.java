package mx.vv;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Bloque vivo: un mob invisible que lleva encima una entidad vanilla "block_display" con el estado REAL del bloque,
 * asi se ve la textura/modelo exacto de cualquier bloque de la version actual (y de packs de texturas).
 */
public class LivingBlockEntity extends PathfinderMob {
	private BlockState block = Blocks.STONE.defaultBlockState();
	private List<ItemStack> items = new ArrayList<>();
	private UUID display = null;

	public LivingBlockEntity(EntityType<? extends LivingBlockEntity> type, Level level) {
		super(type, level);
		this.setPersistenceRequired();
	}

	public void setBlock(BlockState state, List<ItemStack> contents) {
		this.block = state;
		this.items = new ArrayList<>(contents);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.8));
	}

	@Override
	public boolean isInvisible() { return true; }

	private static <T extends Comparable<T>> String valueName(BlockState s, Property<T> p) { return p.getName(s.getValue(p)); }

	private static String stateNbt(BlockState s) {
		StringBuilder sb = new StringBuilder("{Name:\"" + BuiltInRegistries.BLOCK.getKey(s.getBlock()) + "\"");
		if (!s.getProperties().isEmpty()) {
			sb.append(",Properties:{");
			boolean first = true;
			for (Property<?> p : s.getProperties()) {
				if (!first) sb.append(',');
				first = false;
				sb.append('"').append(p.getName()).append("\":\"").append(valueName(s, p)).append('"');
			}
			sb.append('}');
		}
		return sb.append('}').toString();
	}

	private void spawnDisplay(ServerLevel level) {
		UUID id = UUID.randomUUID();
		long m = id.getMostSignificantBits(), l = id.getLeastSignificantBits();
		String uuid = "[I;" + (int) (m >> 32) + "," + (int) m + "," + (int) (l >> 32) + "," + (int) l + "]";
		String cmd = "summon minecraft:block_display " + this.getX() + " " + this.getY() + " " + this.getZ()
				+ " {UUID:" + uuid + ",teleport_duration:3,block_state:" + stateNbt(block)
				+ ",transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.98f,0.98f,0.98f],translation:[-0.49f,0.01f,-0.49f]}}";
		CommandSourceStack src = level.getServer().createCommandSourceStack().withLevel(level).withPosition(this.position()).withSuppressedOutput();
		level.getServer().getCommands().performPrefixedCommand(src, cmd);
		this.display = id;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel sl) {
			if (display == null) {
				spawnDisplay(sl);
			} else {
				Entity d = sl.getEntity(display);
				if (d != null) {
					if (d.distanceToSqr(this) > 0.0004) d.setPos(this.getX(), this.getY(), this.getZ());
				} else if (this.tickCount > 40 && sl.isLoaded(this.blockPosition())) {
					spawnDisplay(sl); // el display se perdio: se recrea
				}
			}
		}
	}

	private void killDisplay() {
		if (display != null && this.level() instanceof ServerLevel sl) {
			Entity d = sl.getEntity(display);
			if (d != null) d.discard();
		}
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) killDisplay();
		super.remove(reason);
	}

	@Override
	public void die(DamageSource source) {
		if (!this.level().isClientSide() && this.level() instanceof ServerLevel sl) {
			Item it = block.getBlock().asItem();
			if (it != Items.AIR) Block.popResource(sl, this.blockPosition(), new ItemStack(it));
			for (ItemStack s : items) if (!s.isEmpty()) Block.popResource(sl, this.blockPosition(), s.copy());
			items.clear();
			BichitoEntity b = VV.BICHITO.create(sl, EntitySpawnReason.MOB_SUMMONED);
			if (b != null) {
				b.snapTo(this.getX(), this.getY() + 0.1, this.getZ(), this.getYRot(), 0f);
				sl.addFreshEntity(b);
			}
		}
		super.die(source);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.store("Bloque", BlockState.CODEC, block);
		out.store("Items", ItemStack.CODEC.listOf(), items.stream().filter(s -> !s.isEmpty()).toList());
		if (display != null) out.putString("Display", display.toString());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		in.read("Bloque", BlockState.CODEC).ifPresent(b -> this.block = b);
		in.read("Items", ItemStack.CODEC.listOf()).ifPresent(l -> this.items = new ArrayList<>(l));
		String d = in.getStringOr("Display", "");
		if (!d.isEmpty()) {
			try { this.display = UUID.fromString(d); } catch (IllegalArgumentException ignored) { }
		}
	}
}
