package com.arber.combatlab;

import java.lang.reflect.Constructor;
import net.runelite.api.Client;
import net.runelite.client.game.ItemManager;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class CombatReserveCalculatorTest
{
	@Test
	public void constructorUsesOnlyPublicPluginBindings()
	{
		Constructor<?> constructor = CombatReserveCalculator.class.getDeclaredConstructors()[0];
		assertArrayEquals(new Class<?>[]{Client.class, ItemManager.class}, constructor.getParameterTypes());
	}

	@Test
	public void countsAllPotionDoses()
	{
		CombatReserveCalculator.SupplyRestoration prayer =
			CombatReserveCalculator.estimateRestoration("Prayer potion(4)", 99, 80);
		CombatReserveCalculator.SupplyRestoration restore =
			CombatReserveCalculator.estimateRestoration("Super restore(3)", 99, 80);

		assertEquals(108, prayer.getPrayer());
		assertEquals(84, restore.getPrayer());
	}

	@Test
	public void estimatesCommonPvmHealing()
	{
		assertEquals(22, CombatReserveCalculator.estimateRestoration("Manta ray", 99, 99).getHealing());
		assertEquals(22, CombatReserveCalculator.estimateRestoration("Anglerfish", 99, 99).getHealing());
		assertEquals(64, CombatReserveCalculator.estimateRestoration("Saradomin brew(4)", 99, 99).getHealing());
	}

	@Test
	public void unknownItemsDoNotBecomeSupplies()
	{
		CombatReserveCalculator.SupplyRestoration restoration =
			CombatReserveCalculator.estimateRestoration("Dragon dagger(p++)", 99, 99);

		assertEquals(0, restoration.getHealing());
		assertEquals(0, restoration.getPrayer());
	}
}
