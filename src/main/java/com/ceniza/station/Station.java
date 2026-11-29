package com.ceniza.station;

/** Las tres mesas de trabajo de armas. */
public enum Station {
	LATHE("lathe", "Torno metálico"),
	GUNSMITH_BENCH("gunsmith_bench", "Banco de armero"),
	RELOADING_PRESS("reloading_press", "Prensa de recarga");

	public final String id;
	public final String title;

	Station(String id, String title) {
		this.id = id;
		this.title = title;
	}
}
