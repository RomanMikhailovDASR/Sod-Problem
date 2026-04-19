package org.example;

import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.XYChart;

import java.util.ArrayList;
import java.util.List;

public class SodProblem {
    public static void main(String[] args) {
        double[] X = new double[Cons.N];
        double[][] Q = new double[3][Cons.N];
        double[][] QW = new double[3][Cons.N];
        double[][] Qn = new double[3][Cons.N];
        double[][] F = new double[3][Cons.N];

        for (int i = 0; i < Cons.N; i++) {
            X[i] = (i + 0.5) * Cons.Dx;
        }

        // Левые и правые граничные условия
        double RL = 1;
        double UL = 0;
        double PL = 1;

        double RR = 0.125;
        double UR = 0;
        double PR = 0.1;

        // Начальные условия
        for (int i = 0; i < Cons.N; i++) {
            if (X[i] < 0.5) {
                Q[0][i] = RL;
                Q[1][i] = RL * UL;
                Q[2][i] = PL / Cons.Gm1 + 0.5 * RL * UL * UL;
            } else {
                Q[0][i] = RR;
                Q[1][i] = RR * UR;
                Q[2][i] = PR / Cons.Gm1 + 0.5 * RR * UR * UR;
            }
        }

        // Цикл основного рассчета
        QW = laxWendrof(Q, F, Qn);
        reset(Q, F, Qn);
        Q = laxFridrichs(Q, F, Qn);

        output(X, Q, QW);
    }

    private static void reset(double[][] Q, double[][] F, double[][] Qn) {
        double[] X = new double[Cons.N];
        for (int i = 0; i < Cons.N; i++) {
            X[i] = (i + 0.5) * Cons.Dx;
        }

        // Левые и правые граничные условия
        double RL = 1;
        double UL = 0;
        double PL = 1;

        double RR = 0.125;
        double UR = 0;
        double PR = 0.1;

        // Начальные условия
        for (int i = 0; i < Cons.N; i++) {
            if (X[i] < 0.5) {
                Q[0][i] = RL;
                Q[1][i] = RL * UL;
                Q[2][i] = PL / Cons.Gm1 + 0.5 * RL * UL * UL;
            } else {
                Q[0][i] = RR;
                Q[1][i] = RR * UR;
                Q[2][i] = PR / Cons.Gm1 + 0.5 * RR * UR * UR;
            }
        }

        Qn = new double[3][Cons.N];
        F = new double[3][Cons.N];
    }

    private static double[][] laxWendrof(double[][] Q, double[][] F, double[][] Qn) {
        double T = 0;
        double QW[][] = new double[3][Cons.N];
        while (T < Cons.TF) {

            // Оценка размера временного шага
            double Vmax = 0;
            for (int i = 0; i < Cons.N; i++) {
                double R = Q[0][i];
                double U = Q[1][i] / R;
                double P = Cons.Gm1 * (Q[2][i] - 0.5 * R * U * U);
                double C = Math.sqrt(Cons.Gam * P / R);
                Vmax = Math.max(Vmax, Math.abs(U) + C);
            }
            double DT = Cons.CFL * Cons.Dx / Vmax;
            DT = Math.min(DT, Cons.TF - T);

            // Вспомогательный шаг
            flux(Q, F);
            for (int i = 0; i < Cons.N - 1; i++) {
                for (int j = 0; j < 3; j++) {
                    Qn[j][i] = 0.5 * (Q[j][i] + Q[j][i + 1] - DT * (F[j][i + 1] - F[j][i]) / Cons.Dx);
                }
            }
            Qn[0][0] = Qn[0][1];
            Qn[0][Cons.N - 1] = Qn[0][Cons.N - 2];

            // Основной шаг
            flux(Qn, F);
            for (int i = 1; i < Cons.N - 1; i++) {
                for (int j = 0; j < 3; j++) {
//                    Q[j][i] = 0.5 * (Qn[j][i - 1] + Qn[j][i] - DT * (F[j][i] - F[j][i - 1]) / Cons.Dx);
                    Q[j][i] = Q[j][i] - DT * (F[j][i] - F[j][i - 1]) / Cons.Dx; //Лакс-Вендроф
                }
            }
            Q[0][0] = Q[0][1];
            Q[0][Cons.N - 1] = Q[0][Cons.N - 2];

            T = T + DT;

            for (int i = 0; i < Cons.N - 1; i++) {
                for (int j = 0; j < 3; j++) {
                    QW[j][i] = Q[j][i];
                }
            }
        }

        return QW;
    }

    private static double[][] laxFridrichs(double[][] Q, double[][] F, double[][] Qn) {
        double T = 0;
        while (T < Cons.TF) {

            // Оценка размера временного шага
            double Vmax = 0;
            for (int i = 0; i < Cons.N; i++) {
                double R = Q[0][i];
                double U = Q[1][i] / R;
                double P = Cons.Gm1 * (Q[2][i] - 0.5 * R * U * U);
                double C = Math.sqrt(Cons.Gam * P / R);
                Vmax = Math.max(Vmax, Math.abs(U) + C);
            }
            double DT = Cons.CFL * Cons.Dx / Vmax;
            DT = Math.min(DT, Cons.TF - T);

            // Вспомогательный шаг
            flux(Q, F);
            for (int i = 0; i < Cons.N - 1; i++) {
                for (int j = 0; j < 3; j++) {
                    Qn[j][i] = 0.5 * (Q[j][i] + Q[j][i + 1] - DT * (F[j][i + 1] - F[j][i]) / Cons.Dx);
                }
            }
            Qn[0][0] = Qn[0][1];
            Qn[0][Cons.N - 1] = Qn[0][Cons.N - 2];

            // Основной шаг
            flux(Qn, F);
            for (int i = 1; i < Cons.N - 1; i++) {
                for (int j = 0; j < 3; j++) {
                    Q[j][i] = 0.5 * (Qn[j][i - 1] + Qn[j][i] - DT * (F[j][i] - F[j][i - 1]) / Cons.Dx);
                }
            }
            Q[0][0] = Q[0][1];
            Q[0][Cons.N - 1] = Q[0][Cons.N - 2];

            T = T + DT;
        }

        return Q;
    }

    public static void flux(double[][] Q, double[][] F) {
        double R, U, P;
        for (int i = 0; i < Cons.N; i++) {
            R = Q[0][i];
            U = Q[1][i] / R;
            P = Cons.Gm1 * (Q[2][i] - 0.5 * R * U * U);

            F[0][i] = R * U;
            F[1][i] = R * U * U + P;
            F[2][i] = (Q[2][i] + P) * U;
        }
    }

    public static void output(double[] X, double[][] Q, double[][] QW) {
        double[] R = new double[Cons.N];
        double[] U = new double[Cons.N];
        double[] P = new double[Cons.N];
        double[] Th = new double[Cons.N];
        double[] RW = new double[Cons.N];
        double[] UW = new double[Cons.N];
        double[] PW = new double[Cons.N];
        double[] ThW = new double[Cons.N];
        for (int i = 0; i < Cons.N; i++) {
            R[i] = Q[0][i];
            U[i] = Q[1][i] / R[i];
            P[i] = Cons.Gm1 * (Q[2][i] - 0.5 * R[i] * U[i] * U[i]);
            Th[i] = P[i] / R[i];
        }

        for (int i = 0; i < Cons.N; i++) {
            RW[i] = QW[0][i];
            UW[i] = QW[1][i] / RW[i];
            PW[i] = Cons.Gm1 * (QW[2][i] - 0.5 * RW[i] * UW[i] * UW[i]);
            ThW[i] = PW[i] / RW[i];
        }

        List<XYChart> charts = new ArrayList<>();

        charts.add(Graphs.drawGraphicsWithAnalytical("Velosity. " + Cons.N + " points", "X", "U", 0,
                1, 0,1, X, U, UW, Analytical.vel));
        charts.add(Graphs.drawGraphicsWithAnalytical("Density. " + Cons.N + " points", "X", "Rho", 0,
                1, 0,1, X, R, RW, Analytical.rho));
        charts.add(Graphs.drawGraphicsWithAnalytical("Pressure. " + Cons.N + " points", "X", "P", 0,
                1, 0,1, X, P, PW, Analytical.pressure));
        charts.add(Graphs.drawGraphicsWithAnalytical("Temperature. " + Cons.N + " points", "X", "T", 0.6,
                1.2, 0,1, X, Th, ThW, Analytical.temperature));

        new SwingWrapper<>(charts).setTitle("Sod Problem").displayChartMatrix();
    }
}
