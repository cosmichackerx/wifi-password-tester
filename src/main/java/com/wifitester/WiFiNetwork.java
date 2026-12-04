package com.wifitester;

import java.util.regex.*;

    class WiFiNetwork {
        String ssid, auth, encryption, signal;
        String bssid, radio, band, channel; // enriched scan data for the radar view
        WiFiNetwork(String ssid, String auth, String encryption, String signal) {
            this.ssid = ssid; this.auth = auth; this.encryption = encryption; this.signal = signal;
        }
        int signalPercent() {
            if (signal == null) return -1;
            Matcher m = Pattern.compile("(\\d+)").matcher(signal);
            return m.find() ? Integer.parseInt(m.group(1)) : -1;
        }
        /** Rough dBm from the Windows 0-100 signal quality (linear between -100 and -50 dBm). */
        double signalDbm() {
            int pct = signalPercent();
            return pct < 0 ? Double.NaN : (pct / 2.0) - 100.0;
        }
        /**
         * ESTIMATED distance in metres from signal strength using a log-distance path-loss
         * model (ref -40 dBm @ 1 m, path-loss exponent 2.5). Indicative only — Wi-Fi scanning
         * cannot measure true range.
         */
        double estimatedDistanceMeters() {
            double dbm = signalDbm();
            if (Double.isNaN(dbm)) return -1;
            double d = Math.pow(10, (-40.0 - dbm) / 25.0);
            return Math.max(0.5, d);
        }
        int channelNum() {
            if (channel == null) return -1;
            Matcher m = Pattern.compile("(\\d+)").matcher(channel);
            return m.find() ? Integer.parseInt(m.group(1)) : -1;
        }
        String bandLabel() {
            if (band != null && !band.trim().isEmpty()) return band.trim();
            int ch = channelNum();
            if (ch <= 0) return "—";
            if (ch <= 14) return "2.4 GHz";
            if (ch >= 32 && ch <= 196) return "5 GHz";
            return "—";
        }
        /** Wi-Fi generation label derived from the 802.11 radio type. */
        String genLabel() {
            if (radio == null) return "";
            String r = radio.toLowerCase();
            if (r.contains("be")) return "Wi-Fi 7";
            if (r.contains("ax")) return "Wi-Fi 6";
            if (r.contains("ac")) return "Wi-Fi 5";
            if (r.contains("n"))  return "Wi-Fi 4";
            if (r.contains("g") || r.contains("a") || r.contains("b")) return "Legacy";
            return radio;
        }
        /**
         * A STABLE synthetic bearing (radians, clockwise from North) derived from identity so
         * blips keep their spot between refreshes. This is NOT a real direction — Wi-Fi gives
         * no angle-of-arrival from a single adapter.
         */
        double layoutAngleRad() {
            String key = (bssid != null && !bssid.trim().isEmpty()) ? bssid : (ssid != null ? ssid : "x");
            int h = key.hashCode();
            double deg = ((h % 360) + 360) % 360;
            return Math.toRadians(deg);
        }
        @Override public String toString() {
            return ssid + " (" + (auth != null ? auth : "Unknown") + ", " + (encryption != null ? encryption : "Unknown") + ")";
        }
    }
