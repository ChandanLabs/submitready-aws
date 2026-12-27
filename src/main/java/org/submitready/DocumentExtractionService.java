package org.submitready;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class DocumentExtractionService {
 private static final long MAX_BYTES=5_000_000L;
 public Map<String,Object> extract(MultipartFile file) throws IOException {
  if(file==null||file.isEmpty()) throw new IllegalArgumentException("Choose a non-empty PDF or TXT file.");
  if(file.getSize()>MAX_BYTES) throw new IllegalArgumentException("File exceeds the 5 MB processing limit.");
  String contentType=file.getContentType()==null?"":file.getContentType().toLowerCase(Locale.ROOT);
  String filename=file.getOriginalFilename()==null?"":file.getOriginalFilename().toLowerCase(Locale.ROOT);
  String text; String type;
  if("application/pdf".equals(contentType)||filename.endsWith(".pdf")) {
   type="application/pdf";
   try(PDDocument doc=Loader.loadPDF(file.getBytes())) { text=new PDFTextStripper().getText(doc); }
   catch(IOException ex){throw new IllegalArgumentException("PDF could not be read. It may be damaged, encrypted, or image-only.",ex);}
  } else if("text/plain".equals(contentType)||filename.endsWith(".txt")) {
   type="text/plain"; text=new String(file.getBytes(),StandardCharsets.UTF_8);
  } else throw new IllegalArgumentException("Only PDF and plain-text files are accepted.");
  Map<String,Object> r=new LinkedHashMap<>(); r.put("filename",file.getOriginalFilename());r.put("contentType",type);
  r.put("sizeBytes",file.getSize());r.put("extractedText",text);r.put("characterCount",text.length());
  r.put("ocrRequired",type.equals("application/pdf")&&text.isBlank());r.put("storage","NOT_STORED");
  r.put("notice","Processed in memory; file is not persisted. Image-only/scanned PDFs require OCR, which is not enabled yet.");
  return r;
 }
}
