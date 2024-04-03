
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
package rungekutta.adaptive;

import rungekutta.Utils;

/**
 * 
 * 
 * Runge Kutta with adaptive step
 * 
 * 
 * from:
 * https://www.glowscript.org/#/user/wlane/folder/Runge-Kutta/program/Runge-Kutta-Adaptive-Step
 * 
 * 
 * @author Giuseppe Formetta, Daniele Andreis
 *
 */
public abstract class AdaptiveRungeKutta4 {

	// control value
	static final double DT_MIN = 0.005;
	static final double DT_MAX = 0.1;
	static final double MIN_SCALE_FACTOR = 0.125;
	static final double MAX_SCALE_FACTOR = 4.0;
	static final int ATTEMPTS = 12;
	private static final double[] RK_45_COEFF = null;
	private static final double[] RK_45_ERR_COEFF = new double[] { 1.0/360, -128.0/4275, -2197.0/75240.0,0.02, 2.0/55.0};
	double a2 = 0.25;
	double a3 = 0.375;
	double a4 = 12.0/13.0;
	double a6 = 0.5;
	double b21 = 0.25;
	double b31 = 3.0/32;
	double b32 = 9.0/32;
	double b41 = 1932.0/2197;
	double b42 = -7200.0/2197;
	double b43 = 7296.0/2197;
	double b51 = 439.0/216;
	double b52 = -8.0;
	double b53 = 3680.0/513;
	double b54 = -845.0/4104;
	double b61 = -8.0/27;
	double b62 = 2.0;
	double b63 = -3544.0/2565;
	double b64 = 1859.0/4104;
	double b65 = -11.0/40;
	double err_exponent = 1.0 / 7.0;
	double[] output;

	protected AdaptiveRungeKutta4() {
	}

	// RK4
	public double[] run(double storageStart, double in, double rkiter) throws Exception {
		double dt = Math.min(1.0 / rkiter, 1.0);
		double t = 0;
		output = new double[getOutDimension() + 1];
		output[0] = storageStart;
		while (t < 1.0) {
			for (int k = 0; k < 12; k++) {
				double tolerance = 0.001 / (1 - t);
				dt = Math.min(dt, 1.0 - t);
				double[] k1 = computeFunction(output[0], in);
				double[] getRK45Coefficent = this.computeValue(output[0], dt, k1, RK_45_COEFF, in);
				double[] tmpOutput = this.getOutput(dt, in, getRK45Coefficent);
				double error = this.getError(getRK45Coefficent,RK_45_ERR_COEFF);
				double scale = MIN_SCALE_FACTOR;
				if (error == 0.0) {
					scale = MAX_SCALE_FACTOR;
				}
				double yy = 0.0;
				if (Math.abs(output[0]) == 0.0) {
					yy = tolerance;
				} else {
					yy = Math.abs(output[0]);
				}
				scale = 0.8 * Math.pow(tolerance * yy / error, err_exponent);
				scale = Math.min(Math.max(scale, MIN_SCALE_FACTOR), MAX_SCALE_FACTOR);
			    dt = dt * scale;
				dt = checkDt(t, dt * scale);
				if (error < (tolerance * yy) || k==11) {
					output = tmpOutput;
					t = t + dt;
					break;
				}
			}
		}
		return output;

	}

	private double getError(double k1, double[] rkCoeff, double coeff[]) {
		return k1*coeff[0]+rkCoeff[1]*coeff[1]+rkCoeff[2]*coeff[2]+rkCoeff[3]*coeff[3]+rkCoeff[4]*coeff[4];
	}

	private double checkDt(double t, double dt) {
		if (t + dt > 1.0) {
			return 1.0 - t;
		}
		if (dt < DT_MIN) {
			return DT_MIN;
		}
		else if(dt > DT_MAX) {
			return DT_MAX;
		}
		return dt;
	}

	private double[] getOutput(double dt, double in, double[] slopesValue) {

		
		
		double storageStart = output[0];
		double totalOutput = 0;
		double[] tmpOutput = new double[output.length];
		tmpOutput[0] = output[0] + dt * slopesValue[0];
		int i = 0;
		for (i = 1; i < output.length - 1; i++) {
			double tmpValue = dt * slopesValue[i];
			tmpOutput[i] = tmpOutput[i] + tmpValue;
			totalOutput = +tmpValue;
		}
		tmpOutput[i] = output[i] + Math.abs(storageStart - tmpOutput[0] + dt * in - totalOutput);
		return tmpOutput;
	}

	private double[] computeValue(double storagePreviousStep, double dt, double[] k1,  double in) {
		double h2 = a2 * dt;
		double h3 = a3 * dt; 
		double h4 = a4 * dt; 
		double h6 = a6 * dt;

		double[] k2 = computeFunction((storagePreviousStep) + params[0] * dt * k1[0], in);
		double[] k3 = computeFunction(storagePreviousStep + params[1] * dt * k2[0], in);
		double[] k4 = computeFunction(storagePreviousStep + params[2] * dt * k3[0], in);
		double[] k5 = computeFunction(storagePreviousStep + params[2] * dt * k3[0], in);
		double[] k6 = computeFunction(storagePreviousStep + params[2] * dt * k3[0], in);

		double[] result = new double[k1.length];
		for (int i = 0; i < k1.length; i = i + 1) {
			result[i] = Utils.getRKMean(k1, k2, k3, k4,k5,k6, i);
		}

		return result;
	}

	protected abstract double[] computeFunction(double storage, double in);

	protected abstract int getOutDimension();
}
