package utils; /**
 * Created by Zhang Chen(zhangchen.shaanxi@gmail.com) on 2017/3/2.
 */

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FileUtils {
    public static final String outputDir = "E:\\Document\\我的\\研究生毕业论文\\实验\\数据采集性能\\GatherLatency\\";
    public static SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss-");
    public static Date date = new Date();
    public static final String prefix = format.format(date);

    public static void main(String[] args){
        FileUtils.processResult();
    }

    public static boolean writeGatherLatency(String content) {
        FileWriter fileWriter = null;
        try {
            fileWriter = new FileWriter(outputDir + prefix + "GatherLatency.tsv", true);
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            fileWriter.write(content + "\n");
            fileWriter.flush();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void processResult(){
        BufferedReader reader=null;
        try {
            reader=new BufferedReader(new FileReader("E:\\Document\\我的\\研究生毕业论文\\实验\\数据采集性能\\latency.tmp.txt"));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        List<Double> introspection_latencys=new ArrayList<Double>();
        List<Double> transfer_latency=new ArrayList<Double>();
        List<Double> total_latency=new ArrayList<Double>();
        String line=null;
        try {
            line=reader.readLine();
            while (line != null) {
                String[] values = line.split("\t");
                introspection_latencys.add(Double.parseDouble(values[0]));
                total_latency.add(Double.parseDouble(values[1]));
                line = reader.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }


        for(int i=0;i<introspection_latencys.size();i++){
            int round=i/2;
            int introspection_time_this_round=0;

           transfer_latency.add(total_latency.get(i)
                   -introspection_latencys.get(round*2)
                   -introspection_latencys.get(round*2+1));
        }

        FileWriter writer=null;
        try {
            writer=new FileWriter("E:\\Document\\我的\\研究生毕业论文\\实验\\数据采集性能\\"+prefix+"latency.txt");
            for(int i=0;i<introspection_latencys.size();i++){
                String content=String.format("%.3f", introspection_latencys.get(i)/1000)+"\t"+String.format("%.3f", transfer_latency.get(i)) + "\t" +String.format("%.3f",  total_latency.get(i) / 1000) + "\n";
                writer.write(content);
                writer.flush();

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
