/* ·{┼}· | MCTextFileUtils | EntriesTextFile.java | MicroCodes.me | 2025 */
package me.microcodes.textfileutils;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads text content using the first row
 * as headers and the each line as an entry. 
 */
/* ·{┼}· | MCTextFileUtils | EntriesTextFile.java | MicroCodes.me | 2025 */
public class EntriesTextFile {
	/**
	 * First row will be used as headers
	 * Content is always trimmed
	 */
	public static List<Map<String, String>> map(File f, String separator) throws ParseException, IOException{
		return map(Files.readAllLines(f.toPath(), Charset.forName("UTF-8")), separator);
	}
	
	public static List<Map<String, String>> map(String[] textLines, String separator) throws ParseException{
		ArrayList<String> lines = new ArrayList<String>();
		for (String l : textLines) {
			lines.add(l);
		}
		
		return map(lines, separator);
	}
	
	/**
	 * First row will be used as headers
	 * Content is always trimmed
	 */
	public static List<Map<String, String>> map(List<String> textLines, String separator) throws ParseException{
		ArrayList<Map<String, String>> entries = new ArrayList<>();
		
		String line;		
		String[] header = null;
		String[] data;
		for (int k = 0; k < textLines.size(); k++) {
			line = textLines.get(k);
			line = line.trim();
			
			if(line.startsWith("#") || line.length() == 0) {
				continue;
			} 
			if(header == null) {
				header = line.split(separator);
				for (int i = 0; i < header.length; i++) {
					header[i] = header[i].trim();
				}
				continue;
			}
			
			data = line.split(separator);
			if(data.length > header.length) {
				throw new ParseException("Line has more data than cols in the header", k);
			}
			HashMap<String, String> map = new HashMap<>();
			for (int i = 0; i < data.length; i++) {
				map.put(header[i], data[i].trim());
			}
			
			entries.add(map);
		}
		return entries;
	}
}
/* ·{┼}· | MCTextFileUtils | EntriesTextFile.java | MicroCodes.me | 2025 */
