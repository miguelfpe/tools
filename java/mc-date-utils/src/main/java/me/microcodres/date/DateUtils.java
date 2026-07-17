package me.microcodres.date;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

@SuppressWarnings("deprecation")
public class DateUtils {
	public static long MINUTE_MILLIS = 60 * 1000;
	public static long HOUR_MILLIS = 60 * MINUTE_MILLIS;
	public static long DAY_MILLIS = 24 * HOUR_MILLIS;	
		
	public static boolean isBettween(
			Date d, Date from, Date to){
		return !d.before(from) && d.before(to);
	}
	
	public static Date addHours(Date d, int qty){
		return new Date(d.getTime() + qty * HOUR_MILLIS);
	}
	
	public static Date addMinutes(Date d, int qty){
		return new Date(d.getTime() + qty * MINUTE_MILLIS);
	}

	public static Date addDays(Date d, int qty){
		return new Date(d.getTime() + qty * DAY_MILLIS);
	}
	
	public static boolean between(Date d, Date from, Date to){
		return !d.before(from) && d.before(to);
	}

	private static void clearUpToSeconds(GregorianCalendar cal){
		cal.set(Calendar.MILLISECOND, 0);
	}
	
	private static void clearUpToMinutes(GregorianCalendar cal){
		clearUpToSeconds(cal);
		cal.set(Calendar.SECOND, 0);
	}
	
	private static void clearUpToHours(GregorianCalendar cal){
		clearUpToMinutes(cal);
		cal.set(Calendar.MINUTE, 0);
	}
	
	private static void clearUpToDays(GregorianCalendar cal){
		clearUpToHours(cal);
		cal.set(Calendar.DATE, 0);
	}
	
	public static Date createStartOfHour(Date d) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		clearUpToHours(cal);
		
		return new Date(cal.getTimeInMillis());
	}
	
	public static Date createEndOfMonth(Date d) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		clearUpToDays(cal);
		cal.set(Calendar.DAY_OF_MONTH, cal.getMaximum(Calendar.DAY_OF_MONTH));
		
		return new Date(cal.getTimeInMillis());
	}
	
	public static Date createEndOfYear(Date d){
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		clearUpToDays(cal);
		cal.set(Calendar.MONTH, Calendar.DECEMBER);
		cal.set(Calendar.DAY_OF_MONTH, cal.getMaximum(Calendar.DAY_OF_MONTH));
		cal.set(Calendar.HOUR_OF_DAY, 23);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.SECOND, 59);
		cal.set(Calendar.MILLISECOND, 0);
		
		return new Date(cal.getTimeInMillis());
	}
	
	public static Date createStartOfYear(Date d){
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		clearUpToDays(cal);
		cal.set(Calendar.MONTH, Calendar.JANUARY);
		cal.set(Calendar.DAY_OF_MONTH, cal.getMinimum(Calendar.DAY_OF_MONTH));
		
		return new Date(cal.getTimeInMillis());
	}
	
	public static Date createStartOfMonth(Date d) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		clearUpToDays(cal);
		cal.set(Calendar.DAY_OF_MONTH, cal.getMinimum(Calendar.DAY_OF_MONTH));
		
		return new Date(cal.getTimeInMillis());
	}

	public static Date createEndOfDay() {
		return createEndOfDay(new Date());
	}
	
	public static Date createEndOfDay(long d) {
		return createEndOfDay(new Date(d));
	}
	
	public static Date createEndOfDay(Date d) {
		return createEndOfDay(d, false);
	}
	
	public static Date createEndOfDay(Date d, boolean ignoreTimeZone) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		if (ignoreTimeZone) {
			cal.add(Calendar.MINUTE, d.getTimezoneOffset());
		}
		cal.set(Calendar.HOUR_OF_DAY, 23);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.SECOND, 59);
		cal.set(Calendar.MILLISECOND, 0);
		
		return new Date(cal.getTimeInMillis());
	}
	
	
	public static Date createStartOfDay() {
		 return createStartOfDay(new Date());
	}
	
	public static Date createStartOfDay(long d) {
		 return createStartOfDay(new Date(d));
	}
	
	public static Date createStartOfDay(Date d) {
		return createStartOfDay(d, false);
	}
	
	public static Date createStartOfDay(Date d, boolean ignoreTimeZone) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		if (ignoreTimeZone) {
			cal.add(Calendar.MINUTE, d.getTimezoneOffset());
		}
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		
		return new Date(cal.getTimeInMillis());
	}
	
	public static Date createEndOfWeek(Date d) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		clearUpToDays(cal);
		cal.set(Calendar.DAY_OF_WEEK, cal.getMaximum(Calendar.DAY_OF_WEEK));
		
		return new Date(cal.getTimeInMillis());
	}
	
	public static Date createStartOfWeek(Date d) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(d);
		clearUpToDays(cal);
		cal.set(Calendar.DAY_OF_WEEK,cal.getFirstDayOfWeek());
		
		return new Date(cal.getTimeInMillis());
	}
	
	public static Date createDate(int day, int month, int year) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.set(year, month, day);
		return cal.getTime();
	}
	
	public static int getCurrentYear(){
		return new Date().getYear() + 1900;
	}
	
	public static int calculateAge(Date birthDate, Date referenceDate) {
		int yearsDiff = referenceDate.getYear() - birthDate.getYear();
		if (referenceDate.getMonth() < birthDate.getMonth()) {
			return yearsDiff - 1;
		}
		if (referenceDate.getDate() < birthDate.getDate()) {
			return yearsDiff - 1;
		}
		return yearsDiff;
	}
	
	public static void main(String[] args) {
		System.out.println(createStartOfHour(new Date()));
	}
}
