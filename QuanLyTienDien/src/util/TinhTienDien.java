
package util;

public class TinhTienDien {
    public static double calculateTotal(int kwh){
        if(kwh <= 0) return 0;
        
        double tong = 0;
        //cho 50kwh dau tien
        if(kwh <= 50){
            tong = kwh*1806;
        }
        //tu 51 den 100 kwh
        else if (kwh <= 100){
            tong = (50*1806) + ((kwh - 50) * 1866);
        }
        //tu 101 den 200 kwh
        else if(kwh <= 200){
            tong = (50*1806)+ (50*1866) + ((kwh - 100) * 2167);
        }
        //tren 200 kwh
        else{
            tong = (50*1806)+ (50*1866) + (100*2167)+((kwh - 200)*2729);
        }
        // cong them 8% VAT
        return tong * 1.08;
    }
}
