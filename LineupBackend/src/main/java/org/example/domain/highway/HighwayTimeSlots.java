package org.example.domain.highway;

public final class HighwayTimeSlots {

    public static final int TOTAL_LINES = 180;
    public static final int TOTAL_DAYS = 30;
    public static final int SLOTS_PER_HOUR = 4; // 15 min cada
    public static final int SLOTS_PER_DAY = 24 * SLOTS_PER_HOUR; // 96 intervalos de 15 min por dia
    public static final int TOTAL_SLOTS_MONTH = TOTAL_DAYS * SLOTS_PER_DAY; // 2.880 intervalos de 15 min

    private HighwayTimeSlots() {}

    public static int toSlotIndex(int day, int hour, int minute) {
        int clampedDay = Math.max(1, Math.min(TOTAL_DAYS, day));
        int clampedHour = Math.max(0, Math.min(23, hour));
        int minuteSlot = Math.max(0, Math.min(3, minute / 15));
        return ((clampedDay - 1) * SLOTS_PER_DAY) + (clampedHour * SLOTS_PER_HOUR) + minuteSlot;
    }

    public static int slotToDay(int slotIndex) {
        int clamped = Math.max(0, Math.min(TOTAL_SLOTS_MONTH - 1, slotIndex));
        return (clamped / SLOTS_PER_DAY) + 1;
    }

    public static int slotToHour(int slotIndex) {
        int clamped = Math.max(0, Math.min(TOTAL_SLOTS_MONTH - 1, slotIndex));
        int inDay = clamped % SLOTS_PER_DAY;
        return inDay / SLOTS_PER_HOUR;
    }

    public static int slotToMinute(int slotIndex) {
        int clamped = Math.max(0, Math.min(TOTAL_SLOTS_MONTH - 1, slotIndex));
        return (clamped % SLOTS_PER_HOUR) * 15;
    }

    public static String formatSlotTimestamp(int slotIndex) {
        if (slotIndex >= TOTAL_SLOTS_MONTH) {
            return "Dia 30 • 24:00";
        }
        int d = slotToDay(slotIndex);
        int h = slotToHour(slotIndex);
        int m = slotToMinute(slotIndex);
        return String.format("Dia %02d • %02d:%02d", d, h, m);
    }

    public static String formatDuration(int durationSlots) {
        int totalMinutes = Math.max(15, durationSlots * 15);
        int days = totalMinutes / (24 * 60);
        int remMinutes = totalMinutes % (24 * 60);
        int hours = remMinutes / 60;
        int mins = remMinutes % 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (mins > 0 || sb.isEmpty()) sb.append(mins).append("min");
        return sb.toString().trim();
    }
}

