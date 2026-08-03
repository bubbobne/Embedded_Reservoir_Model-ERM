package it.geoframe.blogspot.canopy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;

import org.hortonmachine.gears.io.timedependent.OmsTimeSeriesIteratorReader;
import org.junit.Test;

import canopyOut.WaterBudgetCanopyOUT;
import groundWater.WaterBudgetGroundWater;
import utils.TestUtility;

/**
 * 
 * Test for Canopy module.
 * 
 * 
 * 
 * @author Giuseppe Formetta, Daniele Andreis
 *
 */

public class VerifyCanopy extends TestUtility {

	/**
	 * Verify that mass is conserved, for each time step and globally.
	 * 
	 * 
	 * @throws Exception
	 */
	@Test
	public void tesSampleCase() throws Exception {


		WaterBudgetCanopyOUT waterBudget = new WaterBudgetCanopyOUT();

		int t = 1;
		double s = 0;
		double balance = 0;
		while (t<100) {
			waterBudget.RKiter = 100;
			waterBudget.p = 0.3;
			waterBudget.kc = 0.5;
			HashMap<Integer, double[]> id2ValueMap = new HashMap<>();
			id2ValueMap.put(BASIN_ID, new double[] { 10 });
			waterBudget.inHMRain = id2ValueMap;
			HashMap<Integer, double[]> id2ValueMap2 = new HashMap<>();
			id2ValueMap2.put(BASIN_ID, new double[] { 7 });

			waterBudget.inHMETp = id2ValueMap2;
			HashMap<Integer, double[]>id2ValueMap3 = new HashMap<Integer, double[]>();
			id2ValueMap3.put(853, new double[] { Double.NaN });
			waterBudget.inHMLAI = id2ValueMap3;
			waterBudget.tTimestep = MINUTES_TIME_STEP;
			waterBudget.process();
			HashMap<Integer, double[]> outHMStorage = waterBudget.outHMStorage;
			HashMap<Integer, double[]> outHMET = waterBudget.outHMAET;
			HashMap<Integer, double[]> outHThroughfall = waterBudget.outHMThroughfall;
			double sto = outHMStorage.get(BASIN_ID)[0];
			if (t > 1) {
				double tmpBalance = sto - s - 10 + outHThroughfall.get(BASIN_ID)[0] + outHMET.get(BASIN_ID)[0];
				assertEquals(tmpBalance, 0, TOLLERANCE);
				balance = balance + Math.abs(tmpBalance);
			}
			assertEquals(balance, 0, TOLLERANCE);
			s = sto;
			t = t + 1;
		}



	}
	protected final static String START_DATE_2 = "2017-01-01 01:00";
	protected final static String END_DATE_2 = "2018-09-30 00:00";
	protected final static int BASIN_ID_2 = 4833;

	/**
	 * Verify that mass is conserved, for each time step and globally.
	 * 
	 * 
	 * @throws Exception
	 */
//	@Test
//	public void testMydata() throws Exception {
//
//		String inPathToPrec = "/home/andreisd/Documents/project/GWS2022/OMS_project_val_di_non/OMS_project/data/Trentino/Noce/geomorphology/Noce/net100/km10/4833/precipitation_4833.csv";
//		String inPathToET = "/home/andreisd/Documents/project/GWS2022/OMS_project_val_di_non/OMS_project/data/Trentino/Noce/geomorphology/Noce/net100/km10/4833/ET_PriestleyTaylor_allsky_4833.csv";
//
//		OmsTimeSeriesIteratorReader ETReader = getTimeseriesReader(inPathToET, FID, START_DATE_2, END_DATE_2,
//				MINUTES_TIME_STEP);
//		OmsTimeSeriesIteratorReader RainReader = getTimeseriesReader(inPathToPrec, FID, START_DATE_2, END_DATE_2,
//				MINUTES_TIME_STEP);
//
//		WaterBudgetCanopyOUT waterBudget = new WaterBudgetCanopyOUT();
//		RainReader.tTimestep =60;
//		ETReader.tTimestep =60;
//
//		int t = 1;
//		double s = 0;
//		double balance = 0;
//		while (RainReader.doProcess) {
//			waterBudget.RKiter = 10;
//			waterBudget.p = 0.8880331046728323;
//			waterBudget.kc = 0.2754773505506556;
//			RainReader.nextRecord();
//			HashMap<Integer, double[]> id2ValueMap = RainReader.outData;
//			waterBudget.inHMRain = id2ValueMap;
//			double inRain = id2ValueMap.get(BASIN_ID_2)[0];
//			ETReader.nextRecord();
//			id2ValueMap = ETReader.outData;
//			double inEt = ETReader.outData.get(BASIN_ID_2)[0];
//			waterBudget.inHMETp = id2ValueMap;
//			id2ValueMap = new HashMap<Integer, double[]>();
//			id2ValueMap.put(4833, new double[] { Double.NaN });
//			waterBudget.inHMLAI = id2ValueMap;
//			waterBudget.tTimestep = MINUTES_TIME_STEP;
//			waterBudget.process();
//			HashMap<Integer, double[]> outHMStorage = waterBudget.outHMStorage;
//			HashMap<Integer, double[]> outHMET = waterBudget.outHMAET;
//			HashMap<Integer, double[]> outHThroughfall = waterBudget.outHMThroughfall;
//			double sto = outHMStorage.get(BASIN_ID)[0];
//			if (t > 1) {
//				double tmpBalance = sto - s - inRain + outHThroughfall.get(BASIN_ID_2)[0] + outHMET.get(BASIN_ID_2)[0];
//				assertEquals(tmpBalance, 0, TOLLERANCE);
//				balance = balance + Math.abs(tmpBalance);
//			}
//			assertEquals(balance, 0, TOLLERANCE);
//			s = sto;
//			t = t + 1;
//		}
//
//		ETReader.close();
//		RainReader.close();
//
//	}
}
