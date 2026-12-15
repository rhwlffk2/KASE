package kase;
import java.util.regex.*;

/** A narrow, opt-in second decision for requests containing a single explicit deadline and quantity. */
final class Consensus {
 private static final String ITEM="상자|물건|제품|샘플|도면|사진|파일|부품|자료|봉투|연필|화분|박스|포장지|스티커|모니터|케이블|의자|컵|배터리|가방|노트북|시제품|책자|시료|장비|서류|종이컵|인쇄물|상품|시계|필터|충전기";
 private static final Pattern ORDER=Pattern.compile("("+Extract.DAY.pattern()+"|수요이|다음주수요이)(오전|오후)([0-9]{1,2})시([0-9]{1,2}분)?까지("+ITEM+")([0-9]{1,3}개|한계|세계)를(보내|확인|전달|발송|준비|배달|가져다|챙겨|포장|주문|출고|구매|옮겨|가져와|교체)(?:해)?주세요");
 // Keep explicit product orders with an unparsed qualifier out of automatic acceptance.
 static boolean unclear(String text){
  String s=Verify.canon(text);
  if(Extract.due(s).equals("-"))return false;
  Matcher m=Pattern.compile("(?:"+ITEM+")([가-힣0-9,]{1,12}?)(?:를|을)(?:보내|전달|발송|준비|배달|가져다|챙겨|포장|주문|출고|구매|옮겨|가져와|교체)(?:해)?주세요").matcher(s);
  while(m.find())if(!m.group(1).matches("[1-9][0-9]*(?:개|대|장|건|묶음|세트|박스|상자)"))return true;
  return false;
 }
 static String corrected(String raw){
  String s=Verify.canon(raw);
  if(Extract.has(s,"취소|변경|철회|말고|아니|정정|대신|매일|모래|하지마|필요없|말아|다시말|[~～]|또는"))return null;
  Matcher m=ORDER.matcher(s);
  if(!m.find())return null;
  String outer=s.substring(0,m.start())+" "+s.substring(m.end());
  if(Extract.DAY.matcher(outer).find()||Extract.TIME.matcher(outer).find()||
     Extract.has(outer,"오전|오후|내년|다음주|이번주|지난주|다다음|[0-9]+(?:개|금|건|박스|원|만원|장|달러|일|월|시|분|명|번|년|대)|한계|세계|요청취소"))return null;
  // Never silently discard a number elsewhere in the utterance.
  if(!Verify.values(outer).isEmpty())return null;
  String order=m.group().replace("수요이",Confusions.map("수요이")).replace(m.group(6)+"를",Confusions.map(m.group(6))+"를");
  if(!Verify.reason(order).isEmpty()||!order.matches(".*[0-9]+개를.*")||Extract.due(order).equals("-"))return null;
  return order;
 }
 static String rescue(String first,String alt,float[] a,float[] b,String reason){
  if(reason.isEmpty()||alt.isEmpty()||!(a[0]>=.84f&&b[0]>=.84f&&a[1]>=.46f&&b[1]>=.46f))return null;
  String one=corrected(first),two=corrected(alt);
  if(one==null||!one.equals(two))return null;
  if(!first.contains("세계")&&!first.contains("한계")&&!first.contains("수요이"))return null;
  return one;
 }
}
