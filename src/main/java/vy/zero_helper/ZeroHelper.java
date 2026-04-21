package vy.zero_helper;

import net.fabricmc.api.ModInitializer;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;
import vy.zero_helper.commands.CommandManager;
import vy.zero_helper.dragonSimulation.BedTimeSolver;
import vy.zero_helper.dragonSimulation.DragonSimulation;
import vy.zero_helper.dragonSimulation.LowHeightPredictor;

import java.util.HashSet;

public class ZeroHelper implements ModInitializer {
	public static final String MOD_ID = "zero-helper";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
	public static CommandManager COMMAND_MANAGER;
	public static DragonSimulation dragonSimulation;
	public static BedTimeSolver bedTimeSolver;
	public static HashSet<Long> bedTicks = new HashSet<>();
	public static HashSet<Long> noKBBedTicks = new HashSet<>();
	public static HashSet<Long> nonBedDamageTicks = new HashSet<>();
	public static HashSet<Long> arrowTicks = new HashSet<>();
	public static LowHeightPredictor lowHeightPredictor;
	public static float[] heights = new float[200];
	public static boolean[] heightsMarked = new boolean[200];
	public static float[] damages = new float[200];
	public static boolean[] damagesMarked = new boolean[200];

	@Override
	public void onInitialize() {
		Configurator.setLevel("your.mod.package", Level.DEBUG);
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) m
		// ay still be uninitialized.
		// Proceed with mild caution.

		COMMAND_MANAGER = new CommandManager();
	}
}