package com.thermo;

import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class SaveStructures implements ModInitializer {
	public static final String MOD_ID = "savestructures";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
			dispatcher.register(Commands.literal("savestructure")
				.then(Commands.argument("begin", BlockPosArgument.blockPos())
					.then(Commands.argument("end", BlockPosArgument.blockPos())
						.then(Commands.argument("name", StringArgumentType.string())
							.then(Commands.argument("save entities", BoolArgumentType.bool())
								.then(Commands.argument("author", StringArgumentType.string())
									.executes(SaveStructures::saveStructure)))))));
		});
		LOGGER.info("Hello Fabric world!");
	}

	private static int saveStructure(CommandContext<CommandSourceStack> context) {
		Identifier name = Identifier.parse(StringArgumentType.getString(context, "name"));
		twoVec3i pos_size = findPosSize(BlockPosArgument.getBlockPos(context, "begin"), BlockPosArgument.getBlockPos(context, "end"));
		BlockPos pos = new BlockPos(pos_size.a);
		Vec3i size = pos_size.b;
		boolean ignoreEntities = !BoolArgumentType.getBool(context,"save entities");
		String author = StringArgumentType.getString(context, "author");
		ServerLevel serverLevel = context.getSource().getLevel();
		if (size.getX() < 1 || size.getY() < 1 || size.getZ() < 1) {
			context.getSource().sendFailure(Component.literal("Size should be non-zero"));
			return -1;
		}
		StructureBlockEntity.saveStructure(serverLevel, name, pos, size, ignoreEntities, author, true, List.of());
		context.getSource().sendSuccess(() -> Component.literal("Saved to %s.nbt".formatted(name.getPath())), true);
		return 1;
	}

	private static twoVec3i findPosSize(Vec3i posA, Vec3i posB) {
		Vec3i pos, size, max;
		pos = new Vec3i(Math.min(posA.getX(), posB.getX()),Math.min(posA.getY(), posB.getY()),Math.min(posA.getZ(), posB.getZ()));
		max = new Vec3i(Math.max(posA.getX(), posB.getX()),Math.max(posA.getY(), posB.getY()),Math.max(posA.getZ(), posB.getZ()));
		size = max.subtract(pos).offset(1,1,1);
		return new twoVec3i(pos, size);
	}

	private static class twoVec3i {
		public Vec3i a;
		public Vec3i b;
		public twoVec3i(Vec3i a, Vec3i b) {
			this.a = a;
			this.b = b;
		}

	}
}