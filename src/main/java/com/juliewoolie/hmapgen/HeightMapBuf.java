package com.juliewoolie.hmapgen;

public class HeightMapBuf {

  float[] data = null;
  int width = 0;
  int height = 0;

  float[] neighborhood = new float[16];
  double[] columns = new double[4];

  public HeightMapBuf(int width, int height) {
    this.width = width;
    this.height = height;
    this.data = new float[width * height];
  }

  public double sampleBicubic(double x, double y) {
    if (x < 0 || x >= width) {
      return -1;
    }
    if (y < 0 || y >= height) {
      return -1;
    }


    int ix = (int) Math.floor(x);
    int iy = (int) Math.floor(y);

    double fx = x - ix;
    double fy = y - iy;

    int k = 0;

    // Collect 4x4 neighborhood
    for (int m = -1; m <= 2; m++) {
      for (int n = -1; n <= 2; n++) {
        neighborhood[k++] = sample(ix + n, iy + m);
      }
    }

    // Interpolate along x for each row
    for (int m = 0; m < 4; m++) {
      columns[m] = cubicInterpolate(
          neighborhood[m * 4 + 0],
          neighborhood[m * 4 + 1],
          neighborhood[m * 4 + 2],
          neighborhood[m * 4 + 3],
          fx
      );
    }

    // Interpolate along y
    return (float) cubicInterpolate(columns[0], columns[1], columns[2], columns[3], fy);

  }

  // Cubic interpolation (Catmull-Rom)
  private double cubicInterpolate(double p0, double p1, double p2, double p3, double t) {
    double a0 = -0.5*p0 + 1.5*p1 - 1.5*p2 + 0.5*p3;
    double a1 = p0 - 2.5*p1 + 2.0*p2 - 0.5*p3;
    double a2 = -0.5*p0 + 0.5*p2;
    double a3 = p1;

    return ((a0 * t + a1) * t + a2) * t + a3;
  }

  public double sampleNearest(double x, double y) {
    if (x < 0 || x >= width) {
      return -1;
    }
    if (y < 0 || y >= height) {
      return -1;
    }

    return sample((int) x, (int) y);
  }

  public double sampleBilinear(double x, double y) {
    if (x < 0 || x >= width) {
      return -1;
    }
    if (y < 0 || y >= height) {
      return -1;
    }

    // Floor and ceil indices
    int x0 = (int) Math.floor(x);
    int y0 = (int) Math.floor(y);
    int x1 = x0 + 1;
    int y1 = y0 + 1;

    // Distances from x,y to integer coords
    double dx = x - x0;
    double dy = y - y0;

    // Fetch four neighboring pixels
    double v00 = sample(x0, y0);
    double v10 = sample(x1, y0);
    double v01 = sample(x0, y1);
    double v11 = sample(x1, y1);

    // Bilinear interpolation
    double v0 = v00 * (1 - dx) + v10 * dx;
    double v1 = v01 * (1 - dx) + v11 * dx;
    double interp = v0 * (1 - dy) + v1 * dy;

    // Clamp result to [0,1]
    double result = Math.min(1.0, Math.max(0.0, interp));
    return result;
  }

  private float sample(int x, int y) {
    int ptr = (y * width) + x;
    return data[ptr];
  }
}
