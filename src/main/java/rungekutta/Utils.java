/*
 * GNU GPL v3 License
 *
 * Copyright 2023 Daniele Andreis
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
package rungekutta;

/**
 * 
 * @author Giuseppe Formetta, Daniele Andreis
 *
 */
public class Utils {

	private static final double C4 = 2197.0/4104.0;
	private static final double C2 = 1408.0 / 2565.0;
	private static final double C1 = 25.0/216.0;
	private static final double C5 = -0.2;

	/**
	 * Evaluate the Runge-Kutta 4 mean;
	 * 
	 * @param k1
	 * @param k2
	 * @param k3
	 * @param k4
	 * @param index
	 * @return
	 */
	public static final double getRKMean(double[] k1, double[] k2, double[] k3, double[] k4, double[] k5, double[] k6,
			int index) {
		return (k1[index] *  + C2 * k3[index] + C4 * k4[index]
				+ C5 * k5[index]);
	}

	/**
	 * Evaluate the Runge-Kutta 4 mean;
	 * 
	 * @param k1
	 * @param k2
	 * @param k3
	 * @param k4
	 * @param index
	 * @param den   denominator if is not 6.
	 * @return
	 */
	public static final double getRKMean(double[] k1, double[] k2, double[] k3, double[] k4, int index, double den) {
		return (k1[index] + 2 * k2[index] + 2 * k3[index] + k4[index]) / den;
	}
}
