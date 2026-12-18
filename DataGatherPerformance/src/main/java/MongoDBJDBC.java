/**
 * Created by Zhang Chen(zhangchen.shaanxi@gmail.com) on 2017/4/28.
 */

import com.mongodb.MongoClient;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Sorts;
import org.bson.BsonDocument;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import utils.FileUtils;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;

import static com.mongodb.client.model.Filters.eq;


public class MongoDBJDBC {
    public static void main(String args[]) {
        MongoDatabase db = null;
        MongoClient mongoClient = null;
        try {
            String user = "zhangchen";        // the user name
            String database = "ceilometer";    // the name of the database in which the user is defined
            char[] password = "zhangchen".toCharArray();    // the password as a character array

            MongoCredential credential = MongoCredential.createCredential(user,
                    database,
                    password);

            ServerAddress serverAddress = new ServerAddress("202.117.10.110", 27017);
            // To connect to mongodb server
            mongoClient = new MongoClient(serverAddress, Arrays.asList(credential));

            db = mongoClient.getDatabase("ceilometer");

            MongoCollection<Document> meter = db.getCollection("meter");
            Bson filter = new BsonDocument();
            FindIterable<Document> iterable = meter.find(eq("counter_name", "instance.process.list")).
                    sort(Sorts.descending("timestamp")).limit(1);
            Iterator<Document> iterator = iterable.iterator();
            int index = -1;
            while (iterator.hasNext()) {
                Document sample = iterator.next();
                index++;

                ObjectId id = (ObjectId) sample.get("_id");
                //System.out.println(id.toString());

                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS\'Z\'");
                Date timestamp = (Date) sample.get("timestamp");
                System.out.print(format.format(timestamp));

                Date recorded_at = (Date) sample.get("recorded_at");
                System.out.println("\t"+format.format(recorded_at));

                int latencyMiniSecond = (int) (recorded_at.getTime() - timestamp.getTime());
                //FileUtils.writeGatherLatency("" + latencyMiniSecond);
                FileUtils.writeGatherLatency(sample.toJson());
            }
        } catch (Exception e) {
            System.err.println(e.getClass().getName() + ": " + e.getMessage());
        } finally {
            mongoClient.close();
        }
    }
}