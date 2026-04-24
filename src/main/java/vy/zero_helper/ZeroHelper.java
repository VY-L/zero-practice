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
import vy.zero_helper.dragonSimulation.ZeroTimingAnalyzer;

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
	public static LowHeightPredictor lowHeightPredictor;
	public static float[] heights = new float[200];
	public static boolean[] heightsMarked = new boolean[200];
	public static float[] damages = new float[200];
	public static boolean[] damagesMarked = new boolean[200];

	public static ZeroTimingAnalyzer zeroTimingAnalyzer = new ZeroTimingAnalyzer();

	public static ZeroHelperConfig zeroHelperConfig = new ZeroHelperConfig();

	@Override
	public void onInitialize() {
		Configurator.setLevel("your.mod.package", Level.DEBUG);

		COMMAND_MANAGER = new CommandManager();
	}
}