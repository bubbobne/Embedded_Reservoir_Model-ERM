/*
 * GNU GPL v3 License
 *
 * Copyright 2015 Marialaura Bancheri
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package canopyOut;

import static org.hortonmachine.gears.libs.modules.HMConstants.isNovalue;

import java.util.HashMap;
import java.util.Map.Entry;
import java.util.Set;

import org.hortonmachine.hmachine.geoframe.io.ComponentAbstractDescriptor;

import oms3.annotations.Description;
import oms3.annotations.Execute;
import oms3.annotations.In;
import oms3.annotations.Out;
import oms3.annotations.Role;
import rungekutta.adaptive.AdaptiveRungeKutta4;
import rungekutta.adaptive.CanopyRungeKutta;

/**
 * The component solves the budget for the outer part of the canopy layer.
 * Inputs are: the rain and the potential evapotranspiration Outputs are: the
 * storage and the throughfall.
 * 
 * @author Marialaura Bancheri, Riccardo Busti, Giuseppe Formetta, Daniele
 *         Andreis
 * 
 */

public class WaterBudgetCanopyOUT extends ComponentAbstractDescriptor{

	@Description("Input rain Hashmap")
	@In
	public HashMap<Integer, double[]> inHMRain;

	@Description("Input ETp Hashmap")
	@In
	public HashMap<Integer, double[]> inHMETp;

	@Description("Input CI Hashmap")
	@In
	public HashMap<Integer, double[]> initialConditionS_i;

	@Description("Leaf Area Index Hashmap")
	@In
	public HashMap<Integer, double[]> inHMLAI;

	@Description("coefficient canopy out")
	@In
	@Role(Role.PARAMETER)
	public double kc;

	@Description("Time step")
	@In
	@Role(Role.VARIABLE)
	public double tTimestep;

	@Description("Partitioning coefficient free throughfall")
	@In
	@Role(Role.PARAMETER)
	public double p;

	@Description("RK iterations")
	@In
	public double RKiter = 100;

	@Description("The HashMap with the Actual input of the layer ")
	@Out
	public HashMap<Integer, double[]> outHMActualInput = new HashMap<>();

	@Description("The HashMap with the Actual input of the layer ")
	@Out
	public HashMap<Integer, double[]> outHMActualOutput = new HashMap<>();

	@Description("The output HashMap with the Water Storage  ")
	@Out
	public HashMap<Integer, double[]> outHMStorage = new HashMap<>();

	@Description("The output HashMap with the Throughfall ")
	@Out
	public HashMap<Integer, double[]> outHMThroughfall = new HashMap<>();

	@Description("The output HashMap with the AET ")
	@Out
	public HashMap<Integer, double[]> outHMAET = new HashMap<>();

	@Description("The output HashMap with the AET ")
	@Out
	public HashMap<Integer, double[]> outHMError = new HashMap<>();

	private int step;
	private double ci;
	private CanopyRungeKutta rk = null;

	/**
	 * Process: reading of the data, computation of the storage and outflows
	 *
	 * @throws Exception the exception
	 */
	@Execute
	public void process() throws Exception {
		double eTP;
		double sCanopyMax;
		double rain;

		// reading the ID of all the stations
		Set<Entry<Integer, double[]>> entrySet = inHMRain.entrySet();

		// iterate over the station
		for (Entry<Integer, double[]> entry : entrySet) {
			Integer ID = entry.getKey();

			/** Input data reading */
			rain = inHMRain.get(ID)[0];
			if (isNovalue(rain))
				rain = 0.0;

			double LAI = inHMLAI.get(ID)[0];
			if (isNovalue(LAI))
				LAI = 0.6;
			LAI = (LAI == 0) ? 0.6 : LAI;

			eTP = inHMETp.get(ID)[0];
			if (isNovalue(eTP) || eTP < 0)
				eTP = 0.0;

			sCanopyMax = kc * LAI;

			if (step == 0) {
				init(sCanopyMax, ID, LAI);
			}

			double actualInput = (1 - p) * rain;
			double[] out = rk.run(eTP, ci, actualInput, RKiter);
			storeResultAndUpdate(ID, actualInput, rain, out);
		}
		step++;
	}

	private void init(double sCanopyMax, Integer ID, double LAI) {
		rk = new CanopyRungeKutta(sCanopyMax);
		if (initialConditionS_i != null) {
			ci = initialConditionS_i.get(ID)[0];
			if (isNovalue(ci))
				ci = kc * LAI / 2;
		} else {
			ci = kc * LAI / 2;
		}
	}

	private void storeResultAndUpdate(int ID, double in, double rain, double[] out) {
		double waterStorage = out[0];
		if (waterStorage < 0)
			waterStorage = 0;
		double aet = out[1];
		double actualOutput = out[2];
		double throughfall = actualOutput + p * rain;
		double error = out[3];
		ci = waterStorage;
		outHMStorage.put(ID, new double[] { waterStorage });
		outHMThroughfall.put(ID, new double[] { throughfall });
		outHMAET.put(ID, new double[] { aet });
		outHMActualInput.put(ID, new double[] { in });
		outHMActualOutput.put(ID, new double[] { actualOutput });
		outHMError.put(ID, new double[] { error });

	}
public static void main(String[] args) {
	WaterBudgetCanopyOUT a =  new WaterBudgetCanopyOUT();
	System.out.println(a.getDescription());
	System.out.println(a.getName());
	System.out.println(a.getSignature());
	System.out.println(a.getVersion());


}
}