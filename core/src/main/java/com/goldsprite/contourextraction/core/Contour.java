package com.goldsprite.contourextraction.core;

import java.util.List;

public class Contour {
	public List<Point> points;

	public Contour(List<Point> points) {
		this.points = points;
	}

	public int size() {
		return points.size();
	}
}
