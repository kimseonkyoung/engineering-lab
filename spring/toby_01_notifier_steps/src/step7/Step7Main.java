package step7;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// [과제 1-1] 스코프 애노테이션 import 추가 (org.springframework.context.annotation.Scope)

/*
 * 단계 7: 싱글톤 레지스트리 · 빈의 상태 · 빈의 스코프 (토비 1.6)
 *
 * 출발점: 6단계 완성 코드. 바뀐 곳은 세 군데다.
 *   - OrderService에 보낸 횟수를 세는 필드(sent)가 생겼다 → 상태를 가진 싱글톤 빈
 *   - print를 잠시 끄는 QUIET 깃발 (스레드 실험 때 출력 20만 줄을 막는다)
 *   - KakaoSender는 뺐다
 *
 * ── 예측 (1.6을 읽은 뒤 · 실행 전, 본인) ──
 * P1. sender 빈을 프로토타입으로 바꾸면, 컨텍스트를 만든 직후 SmsSender는 몇 번 만들어졌나 → ___번
 * P2. 그 뒤 getBean("sender")를 두 번 꺼내면 같은 객체인가                              → ___
 * P3. 싱글톤 OrderService를 스레드 2개가 10만 번씩 부르면 sent는 정확히 200000인가     → ___
 *
 * ── 판정 기준 ──
 * R1. afterContext == (P1 숫자)
 * R2. (s1 == s2) == (P2)
 * R3. (본인 작성)  ⇔ P3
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

        // [과제 2] R1, R2 판정 두 줄 (check 사용)

        // ── 2부: 싱글톤 빈의 상태 (1.6.2) ──
        OrderService order = context.getBean("orderService", OrderService.class);
        QUIET = true;

        // [과제 3] 스레드 2개를 만든다. 각 스레드는 order.complete(RECIPIENT)를 100_000번 부른다.
        //          두 스레드를 start 한 뒤, 둘 다 join 으로 끝날 때까지 기다린다.

        QUIET = false;
        System.out.println("sent = " + order.sent + " (기대 200000)");

        // [과제 4] R3 판정 한 줄 (본인 작성)

        // [과제 5] R3가 P3와 다르게 나오면, OrderService를 고쳐 sent가 항상 200000이 되게 한다.
        //          고친 방법과 그 방법의 대가(느려지나? 무엇을 포기하나?)를 주석 한 줄로 적는다.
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
    // [과제 1-2] 이 빈을 프로토타입으로 만드는 애노테이션 한 줄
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
    int sent = 0;                       // ← 새로 생긴 상태: 지금까지 보낸 횟수

    OrderService(Sender sender) {
        this.sender = sender;
    }

    void complete(String customer) {
        sent++;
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
