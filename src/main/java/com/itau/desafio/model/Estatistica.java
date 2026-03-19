package com.itau.desafio.model;

/**
 * Representa as estatísticas calculadas das transações dos últimos N segundos.
 */
public class Estatistica {

    private long count;
    private double sum;
    private double avg;
    private double min;
    private double max;

    public Estatistica() {
        this.count = 0;
        this.sum = 0.0;
        this.avg = 0.0;
        this.min = 0.0;
        this.max = 0.0;
    }

    public Estatistica(long count, double sum, double avg, double min, double max) {
        this.count = count;
        this.sum = sum;
        this.avg = avg;
        this.min = min;
        this.max = max;
    }

    public long getCount() { return count; }
    public double getSum()  { return sum; }
    public double getAvg()  { return avg; }
    public double getMin()  { return min; }
    public double getMax()  { return max; }

    public void setCount(long count) { this.count = count; }
    public void setSum(double sum)   { this.sum = sum; }
    public void setAvg(double avg)   { this.avg = avg; }
    public void setMin(double min)   { this.min = min; }
    public void setMax(double max)   { this.max = max; }
}
