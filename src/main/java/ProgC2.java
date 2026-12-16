import java.time.LocalDateTime;

public class ProgC2 {
    public static void main(String[] args) {
        Observation obs = new Observation();
        obs.waitHour = 31;
        LocalDateTime now = LocalDateTime.now();
        System.out.println(obs.getReactionTime(now));
    }
}
