package com.goldsprite.contourextraction.core;

import java.util.List;

public class Contour {
	public List<Point> points;
	public boolean isExternal;

	public Contour(List<Point> points, boolean isExternal) {
		this.points = points;
		this.isExternal = isExternal;
	}

	public int size() {
		return points.size();
	}
}
