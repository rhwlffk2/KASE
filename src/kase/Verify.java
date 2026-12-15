package kase;
import java.util.*;
import java.util.regex.*;

final class Verify {
 static final String[] NUM={"","한","두","세","네","다섯","여섯","일곱","여덟","아홉","열","열한","열두"};
 static final Pattern DATE=Pattern.compile("([0-9]+)월([0-9]+)일");
 static final Pattern DIGIT=Pattern.compile("[0-9]+(?:[.][0-9]+)?(?:만원|원|개|명|건|장|대|박스|번|월|일|시|분|년|%|kg)?");
 static String canon(String text){
  String s=text.replaceAll("\\s+","").replaceAll("(?<=\\d),(?=\\d{3}(?!\\d))","");
  for(int i=12;i>0;i--)s=s.replaceAll(NUM[i]+"(?=시(?!간)|개(?!발|선)|명|건|장|대|박스)",Integer.toString(i));
  return s.replace("시반","시30분").replaceAll("([0-9]{1,2}):([0-9]{2})(?![0-9])","$1시$2분");
 }
 static String values(String s){
  Matcher m=DIGIT.matcher(canon(s));StringJoiner v=new StringJoiner(",");
  while(m.find())v.add(m.group());
  return v.toString();
 }
 static boolean multiple(Matcher m){return m.find()&&m.find();}
 static String reason(String text){
  String s=canon(text);
  if(Extract.has(s,"(?:한계|두계|세계|네계|한게|두게|세게|네게|[0-9]+[계게])(?:를|만|씩|가|을)"))return "수량 발음 확인";
  if(Extract.has(s,"[0-9]+시(?:바|밤|발|방|판|빤|한)(?![0-9])"))return "분 단위 확인";
  if(multiple(Pattern.compile("[0-9]+개").matcher(s)))return "복수 수량";
  if(Extract.has(s,"[0-9]+시[0-9]+(?![0-9분])|[0-9]+개서"))return "단위 확인";
  if(Extract.has(s,"(?:[가-힣]+[,，]계|[가-힣]곱계|한계|두계|세계|네계|내개|내게|한게|두게|세게|네게|두께|[0-9]+[계게])(?:를|을|만|씩|가|에)?(?:더|다시|만큼|정도)?(?:보내|준비|발송|출고|확인|전달|포장|요청|구매|주문|가져|부탁|필요|추가)"))return "수량 발음 확인";
  if(Extract.has(s,"(?:오전|오후|저녁|아침)(?:1[3-9]|[2-9][0-9])시|[0-9]{1,2}:[0-9](?![0-9])|[0-9]{1,2}시[0-9]{1,2}(?![0-9분])(?:까지|에|로)"))return "시각 범위";
  if(Extract.has(s,"매일|모래|내의일|내이래|다음날|몇시|몇개|[0-9]+~|[0-9]+에서[0-9]+|[0-9]{3,}시|[0-9]{3,}분|[0-9]+시[0-9]{3,}|[0-9]+[.]?[0-9]*개반|(?:오전|오후)0+시"))return "표현 확인";
  Matcher day=Extract.DAY.matcher(s),clock=Extract.TIME.matcher(s),md=DATE.matcher(s);
  if(multiple(day)||multiple(clock)||multiple(md))return "복수 일정";
  if(md.reset().find()){
   try{
    java.time.MonthDay date=java.time.MonthDay.of(Integer.parseInt(md.group(1)),Integer.parseInt(md.group(2)));
    Matcher year=Pattern.compile("([0-9]{4})년").matcher(s);
    if(year.find()&&!date.isValidYear(Integer.parseInt(year.group(1))))return "날짜 범위";
   }
   catch(RuntimeException e){return "날짜 범위";}
   if(day.reset().find())return "날짜 대조";
  }
  if(clock.reset().find()){
   if(Extract.due(s).equals("-")||Extract.has(s,"(?:오전|오후|아침|저녁)0시"))return "시간 또는 날짜 누락";
  }else if(Extract.has(s,"오전|오후|[0-9]분|[0-9]:"))return "시각 확인";
  if(Extract.has(s,"[0-9]{10,}|[0-9]+[가-힣]?[~～][0-9]+|[가-힣][,.]?개를|[,，]개를"))return "숫자 확인";
  return "";
 }
 static String risk(String text,float[] score){
  String reason=reason(text);
  if(!reason.isEmpty())return reason;
  if(text.isEmpty()||!(score[0]>=.78f)||!(score[1]>=.46f))return "낮은 신뢰도";
  return "";
 }
 static String signature(String text){
  String s=canon(text);Matcher d=Extract.DAY.matcher(s);
  return (d.find()?d.group():"")+"|"+Extract.due(s)+"|"+values(text);
 }
 static String review(String first,String second,float[] sc){
  if(!reason(first).isEmpty())return reason(first);
  if(!reason(second).isEmpty()||!signature(first).equals(signature(second)))return "날짜·시간·숫자 불일치";
  return risk(second,sc);
 }
}
