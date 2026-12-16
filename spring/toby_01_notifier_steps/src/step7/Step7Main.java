package step7;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

/*
 * 단계 7: 싱글톤 레지스트리 · 빈의 상태 · 빈의 스코프 (토비 1.6)
 *
 * 출발점: 6단계 완성 코드. 바뀐 곳은 세 군데다.
 *   - OrderService에 보낸 횟수를 세는 필드(sent)가 생겼다 → 상태를 가진 싱글톤 빈
 *   - print를 잠시 끄는 QUIET 깃발 (스레드 실험 때 출력 20만 줄을 막는다)
 *   - KakaoSender는 뺐다
 *
 * ── 예측 (1.6을 읽은 뒤 · 실행 전, 본인) ──
 * P1. sender 빈을 프로토타입으로 바꾸면, 컨텍스트를 만든 직후 SmsSender는 몇 번 만들어졌나 → 2번 (실제 2)
 * P2. 그 뒤 getBean("sender")를 두 번 꺼내면 같은 객체인가                              → 다름 (실제 false)
 * P3. 싱글톤 OrderService를 스레드 2개가 10만 번씩 부르면 sent는 정확히 200000인가     → 아니다 (실제 132,512~145,595)
 *
 * ── 판정 기준 ──
 * R1. afterContext == (P1 숫자)
 * R2. (s1 == s2) == (P2)
 * R3. sent < 200000 ⇔ P3 (본인 작성)
 * R4. 상태를 없앤 뒤 count[0] + count[1] == 200000 (과제 5)
 *
 * 2026-12-16 회사(JDK 8 + 스프링 4.3.25)에서 과제 1~5를 채워 실행했다. 이 파일은 그 결과를 옮긴 것이다.
 * 상태가 있는 버전(sent 필드)은 README의 2부 표에 결과만 남기고, 코드는 상태를 없앤 최종본이다.
 */
public class Step7Main {

    static boolean QUIET = false;
    static final String STEP = "[단계 7]";
    static final String RECIPIENT = "고객";
    static final String ORDER_DONE = "주문이 완료되었습니다";
    static final String PAYMENT_DONE = "결제가 완료되었습니다";
    static final String SMS = "[문자]";

    public static void main(String[] args) throws InterruptedException {

        // ── 1부: 빈의 스코프 (1.6.3) ──
        ApplicationContext context = new AnnotationConfigApplicationContext(NotifierFactory.class);
        int afterContext = SmsSender.count;

        Sender s1 = context.getBean("sender", Sender.class);
        Sender s2 = context.getBean("sender", Sender.class);

        System.out.println("컨텍스트 직후 SmsSender    : " + afterContext);
        System.out.println("getBean 두 번 뒤 SmsSender : " + SmsSender.count);
        System.out.println("s1 == s2                   : " + (s1 == s2));

        check(afterContext == 2, "R1 프로토타입 - 컨텍스트 직후 2개");
        check(s1 != s2, "R2 프로토타입 - 꺼낼 때마다 새 객체");

        // ── 2부: 싱글톤 빈의 상태 (1.6.2) ──
        OrderService order = context.getBean("orderService", OrderService.class);
        QUIET = true;

        int[] count = new int[2];          // 스레드마다 자기 칸만 쓴다 (공유하지 않는 상태)

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 100000; i++) {
                order.complete(RECIPIENT);  // 같이 쓰는 싱글톤 - 바뀌는 필드가 없음
                count[0]++;
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 100000; i++) {
                order.complete(RECIPIENT);
                count[1]++;
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        QUIET = false;
        System.out.println("합계 = " + (count[0] + count[1]) + " (기대 200000)");
        // check(order.sent < 200000, "R3 경쟁으로 줄어듦");   // 상태가 있던 버전: 143,653 / 132,512 / 145,595
        check(count[0] + count[1] == 200000, "R4 상태 없는 서비스");
        // 대가: 도는 도중엔 합계를 볼 곳이 없다. 실시간 합계가 필요하면 공유 카운터와 동시성 제어(AtomicInteger 등)가 다시 필요하다.
    }

    static void check(boolean ok, String name) {
        if (!ok) throw new IllegalStateException("판정 실패 - " + name);
        System.out.println("통과 - " + name);
    }

    static void print(String channel, String to, String message) {
        if (QUIET) return;
        System.out.println(STEP + " " + channel + " " + to + " / " + message);
    }
}

// ---- 설정 정보 (6단계와 같음) ----

@Configuration
class NotifierFactory {

    @Bean
    OrderService orderService() {
        return new OrderService(sender());
    }

    @Bean
    PaymentService paymentService() {
        return new PaymentService(sender());
    }

    @Bean
    @Scope("prototype")
    Sender sender() {
        return new SmsSender();
    }
}

// ---- 약속 ----

interface Sender {
    void send(String to, String message);
}

class SmsSender implements Sender {
    static int count = 0;

    SmsSender() {
        count++;
        System.out.println("SmsSender 생성 # " + count);
    }

    @Override
    public void send(String to, String message) {
        Step7Main.print(Step7Main.SMS, to, message);
    }
}

// ---- 서비스 ----

class OrderService {
    private final Sender sender;

    OrderService(Sender sender) {
        this.sender = sender;
    }

    void complete(String customer) {     // 상태 없음: 바뀌는 필드가 없다
        sender.send(customer, Step7Main.ORDER_DONE);
    }
}

class PaymentService {
    private final Sender sender;

    PaymentService(Sender sender) {
        this.sender = sender;
    }

    void pay(String customer) {
        sender.send(customer, Step7Main.PAYMENT_DONE);
    }
}
