package kase;
// Derived from synthetic Korean requests in the development set.
final class Confusions {
 static String map(String x){
  switch(x){
   case "세계": return "3개"; // n=9
   case "한계": return "1개"; // n=5
   case "수요이": return "수요일"; // n=7
   default: return x;
  }
 }
}
