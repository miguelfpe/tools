package me.microcodes.string;

import java.text.Normalizer;

public class StringUtils {
	
	public static String sanitizeHTML(String input) {
	    if (input == null) return null;
	    return input
	        .replace("&", "&amp;")
	        .replace("<", "&lt;")
	        .replace(">", "&gt;")
	        .replace("\"", "&quot;")
	        .replace("'", "&#39;");
	}
	
	 public static String trimToLength(String s, int maxLen){
		 if(s.length() <= maxLen) {
			 return s;
		 }
		 return s.substring(0, maxLen);
	 }
	
    public static String trimToEnd(String s, int maxLen){
        if(s == null){
            return null;
        }
        s = s.trim();
        
        if(s.length() <= maxLen){
            return s;
        }
        
        int maxLenUntrailed = maxLen - 6;
        int trailStart = s.length() - 3;

        String prefix = s.substring(0, maxLenUntrailed);
        String trail = s.substring(trailStart, trailStart + 3);
        return prefix + "..." + trail;
    }
    
    public static String capEachWord(String s){
    	return capEachWord(s, " ");
    }
    
    public static String capEachWord(String s, String separator){
    	String[] split = s.split(separator);
    	StringBuffer buf = new StringBuffer();
    	for (String w: split) {
    		buf.append(capFirst(w) + separator);
		}
    	return buf.toString().trim();
    }
    
    public static String capFirst(String s){
		if (s == null || s.length() == 0){
			return s;
		}
		String prefix = s.substring(0, 1);
		String sufix = s.length() > 1? s.substring(1).toLowerCase(): "";
		
		return prefix.toUpperCase() + sufix;
	}
    
    /**
     * Limpia puros caracteres diacritos, es decir
     * acentos, dieresis, etc. Reemplaza por su 
     * caracter mas cercano en ingles. Todo lo demas
     * lo deja igual.
     */
    public static String removeDiacritics(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
    
}
