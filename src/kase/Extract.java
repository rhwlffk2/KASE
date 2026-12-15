package kase;
import java.util.*;
import java.util.regex.*;
final class Extract {
 static final Pattern DAY=Pattern.compile("오늘|내일|모레|(?:(?:다음|이번|차)주)?[월화수목금토일]요일");
 static final Pattern TIME=Pattern.compile("(오전|오후|저녁|아침)?([0-9]{1,2}|열두|열한|열|아홉|여덟|일곱|여섯|다섯|네|세|두|한)시(?!간)(?:([0-9]{1,2})분|(반))?");
 static String due(String s){
  s=Verify.canon(s);
  Matcher d=DAY.matcher(s),t=TIME.matcher(s);String day="",time="";
  while(d.find())day=d.group();
  Matcher md=Verify.DATE.matcher(s);if(day.isEmpty()&&md.find()){
   Matcher year=Pattern.compile("[0-9]{4}년").matcher(s);
   day=(year.find()?year.group():"")+md.group();
  }
  while(t.find()){
   String period=t.group(1),n=t.group(2);
   int h=n.matches("[0-9]+")?Integer.parseInt(n):Arrays.asList("","한","두","세","네","다섯","여섯","일곱","여덟","아홉","열","열한","열두").indexOf(n);
   int m=t.group(3)!=null?Integer.parseInt(t.group(3)):t.group(4)!=null?30:0;
   if(h>23||m>59||period!=null&&h>12||period==null&&h>=1&&h<=12)return "-";
   if(period!=null)h=h%12+(period.matches("오후|저녁")?12:0);
   time=String.format(Locale.US,"%02d:%02d",h,m);
  }
  return day.isEmpty()?"-":(day+" "+time).trim();
 }
 static boolean has(String s,String re){return Pattern.compile(re).matcher(s).find();}
 static String extract(String text){
  String s=text.replaceAll("\\s+","");
  boolean cancelled=has(s,"취소|철회|하지마|안해도|필요없");
  boolean changed=has(s,"변경|미뤄|연기|바꿔|당겨");
  boolean other=has(s,"제가|저희가|내가")&&has(s,"드리|드릴|하겠|할게|보낼게|[가-힣]릴게요|겠습니다");
  boolean request=has(s,"주세요|주십시오|주시겠|부탁|해줘|해주실|바랍니다|해줄");
  boolean social=has(s,"안녕|잘지내|주말|날씨|맛있|고맙|감사|수고|건강");
  String kind=cancelled?"취소":changed?"변경":other?"상대":request?"신규":social?"없음":"확인필요";
  if(kind.equals("없음"))return "없음|-|-";
  String[] lines=text.split("(?<=[.!?])\\s+");
  String evidence=lines[lines.length-1];
  String when=cancelled||!Verify.reason(s).isEmpty()?"-":due(s);
  return kind+"|"+when+"|"+evidence.replace('|',' ');
 }

 static String multiple(String s){
  ArrayList<String> results=new ArrayList<>();
  for(String phrase:s.split("(?<=[.!?])\\s+")){
   String item=extract(phrase);
   if(!item.startsWith("없음")&&!results.contains(item))results.add(item);
  }
  return String.join(" / ",results);
 }
}
