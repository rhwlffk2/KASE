package kase;
import java.nio.file.*;
class TestVerify {
 static void check(boolean ok,String data){if(!ok)throw new AssertionError(data);}
 public static void main(String[] args)throws Exception{
  float[] high={.95f,.87f};
  for(String t:new String[]{"내일 오전 9시 1까지","상자 2개와 제품 3개","제품 세계를 보내주세요","봉투 한계를 확인해 주세요","2025년 2월 29일","내일 오후 13시","모래 오후 2시","매일 오전 10시","내일 6시","4월 31일 오후 1시","오늘 오전 10시 60분","오늘 오후 2시 또는 내일 오전 9시","오전 10시","오늘 28시","내일 오후 3:65","내일 오후 0시","오늘 오전 10시에서 오후 2시로 변경"})
   check(!Verify.risk(t,high).isEmpty(),t);
  String a="내일 오후 세 시 반까지 상자 두 개를 보내 주세요.";
  check(Verify.review(a,"내일 오후 3시 30분까지 상자 2개를 보내 주세요.",high).isEmpty(),a);
  for(String t:new String[]{a.replace("두","세"),a.replace("오후","오전"),a.replace("내일","오늘")})
   check(!Verify.review(a,t,high).isEmpty(),t);
  check(!Verify.risk(a,new float[]{.95f,.2f}).isEmpty(),a);
  check(Extract.due("12월 23일 오후 12시").equals("12월23일 12:00"),a);
  check(Verify.risk("세계 경제에 대한 자료를 보내 주세요",high).isEmpty(),a);
  check(Extract.due("2028년 2월 29일 오전 9시").equals("2028년2월29일 09:00"),a);
  var one=new Kase.Reading("내일 오후 세 시까지 상자 세계를 보내 주세요.",.95f,.99f);
  check(Kase.assess(one,null).needsReview(),"missing retry");
  var result=Kase.assess(one,one);
  check(result.corrected()&&result.text().contains("3개")&&result.due().equals("내일 15:00"),"quantity");
  check(Kase.assess(one,new Kase.Reading(one.text().replace("세계","한계"),.95f,.99f)).needsReview(),"conflict");
  check(Kase.assess(new Kase.Reading("오늘 오후 5시 반까지 제품 한 길을 가져다 주세요.",.95f,.99f),null).needsReview(),"unknown unit");
  var pairs=Files.readAllLines(Paths.get("data/pairs.tsv"));
  check(pairs.size()==16 && pairs.stream().allMatch(x->x.split("\t",-1).length==5),"pair schema");
  System.out.println("KASE checks passed");
 }
}
