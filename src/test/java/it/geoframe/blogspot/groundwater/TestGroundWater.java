package it.geoframe.blogspot.groundwater;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;

import org.hortonmachine.gears.io.timedependent.OmsTimeSeriesIteratorReader;
import org.junit.Test;

import canopyOut.WaterBudgetCanopyOUT;
import groundWater.WaterBudgetGroundWater;
import utils.TestUtility;

/**
 * Test for ground water module.
 * 
 * @author Giuseppe Formetta, Daniele Andreis
 *
 */

public class TestGroundWater extends TestUtility {
	/**
	 * Verify that mass is conserved, for each time step and globally.
	 * Constants
	 * 
	 * @throws Exception
	 */
	@Test
	public void testMassConservation() throws Exception {

		String inPathToRecharge = "resources/input/rz_outflow.csv";

		OmsTimeSeriesIteratorReader rechargeReader = getTimeseriesReader(inPathToRecharge, FID, START_DATE, END_DATE,
				MINUTES_TIME_STEP);
		WaterBudgetGroundWater waterBudget = new WaterBudgetGroundWater();
		int t = 1;
		double s = 0;
		double balance = 0;
		waterBudget.RKiter = 100;
		waterBudget.f = 1.06898317789112696;
		waterBudget.e = 0.00001;
		waterBudget.s_GroundWaterMax = 109.10940439050844;

		while (rechargeReader.doProcess) {			
			rechargeReader.nextRecord();
			HashMap<Integer, double[]> id2ValueMap = rechargeReader.outData;
			waterBudget.inHMRechargeValues = id2ValueMap;
			double inRecharge = id2ValueMap.get(BASIN_ID)[0];

			waterBudget.tTimestep = MINUTES_TIME_STEP;
			waterBudget.process();
			HashMap<Integer, double[]> outHMStorage = waterBudget.outHMStorage;
			HashMap<Integer, double[]> outHMDischarge = waterBudget.outHMDischarge_mm;
			double sto = outHMStorage.get(BASIN_ID)[0];
			if (t > 1) {
				double tmpBalance = sto - s - inRecharge + outHMDischarge.get(BASIN_ID)[0];
				assertEquals(0, tmpBalance, TOLLERANCE);
				balance = balance + Math.abs(tmpBalance);
			}
			assertEquals(balance, 0, TOLLERANCE);
			s = sto;
			t = t + 1;
		}
		rechargeReader.close();

	}
	
	@Test
	public void testEmptingReservoir() {
		WaterBudgetGroundWater waterBudget = new WaterBudgetGroundWater();
		int t = 1;
		double sMax = 100;
		double s = sMax;
		HashMap<Integer, double[]> ci = new HashMap<>();
		ci.put(BASIN_ID, new double[] { sMax });
		waterBudget.initialConditionS_i = ci;
		waterBudget.tTimestep = 60;

		waterBudget.RKiter = 100;
		waterBudget.e = 100;
		waterBudget.f = 1.0;
		while (s > 1 && t <= 5) {
			HashMap<Integer, double[]> id2ValueMap = new HashMap<>();
			id2ValueMap.put(BASIN_ID, new double[] { 0 });
			waterBudget.inHMRechargeValues = id2ValueMap;


			try {
				waterBudget.process();
			} catch (Exception e) {
				e.printStackTrace();
			}
			HashMap<Integer, double[]> outHMStorage = waterBudget.outHMStorage;
			double sto = outHMStorage.get(BASIN_ID)[0];
			if (t > 0) {
				System.out.println("time " + t + " storage " + sto);
			}
			s = sto;
			t = t + 1;
		}
		assertTrue("empty in less than 5",waterBudget.outHMStorage.get(BASIN_ID)[0]< 1);

	}

}
