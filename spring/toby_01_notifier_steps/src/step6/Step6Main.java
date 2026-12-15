package step6;

/*
 * 단계 6: 스프링 컨테이너로 조립하기 (토비 1.5 — 스프링의 IoC)
 *
 * 출발점: 5단계 코드(step5/Step5Main.java)를 그대로 복사하고 패키지·클래스 이름만 바꿨다.
 * 2026-12-15 회사(JDK 8 + 스프링 4.3.25)에서 과제 1~6을 채워 실행했다. 이 파일은 그 결과를 옮긴 것이다.
 * 실행 ②는 NotifierFactory의 @Configuration 한 줄을 지우고 R2를 끈 상태다(SmsSender 3번, R3 실패).
 *
 * ── 예측 (12/11, 1.5를 읽은 뒤 · 실행 전, 본인) ──
 * P1. getBean("orderService")를 두 번 꺼내면 같은 객체인가 → 같다
 * P2. 실행하는 동안 SmsSender는 몇 번 만들어지나        → 1번
 * P3. @Configuration만 지우면 SmsSender는 몇 번 만들어지나 → 2번  (실제 3번)
 *
 * ── 판정 기준 ──
 * R1. order1 == order2            ⇔ P1
 * R2. SmsSender.count == 1        ⇔ P2
 * R3. SmsSender.count == 2        ⇔ P3 (본인 작성)
 */

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

public class Step6Main {

    static final String STEP = "[단계 6]";
    static final String RECIPIENT = "고객";
    static final String ORDER_DONE = "주문이 완료되었습니다";
    static final String PAYMENT_DONE = "결제가 완료되었습니다";
    static final String SMS = "[문자]";
    static final String KAKAO = "[카카오]";

    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(NotifierFactory.class);
        OrderService order1 = context.getBean("orderService", OrderService.class);
        OrderService order2 = context.getBean("orderService", OrderService.class);
        PaymentService pay = context.getBean("paymentService", PaymentService.class);
        order1.complete(RECIPIENT);
        pay.pay(RECIPIENT);

        System.out.println("order1 == order2 : " + (order1 == order2));
        System.out.println("SmsSender 생성 횟수 : " + SmsSender.count);

        check(order1 == order2, "R1 같은 객체");
        check(SmsSender.count == 1, "R2 1번");          // 실행 ②에서는 주석 처리
        // check(SmsSender.count == 2, "R3 2번");       // 실행 ②: @Configuration을 지우고 이 줄을 켠다
    }

    static void check(boolean ok, String name) {
        if (!ok) throw new IllegalStateException("판정 실패 - " + name);
        System.out.println("통과 - " + name);
    }

    static void print(String channel, String to, String message) {
        System.out.println(STEP + " " + channel + " " + to + " / " + message);
    }
}

// ---- 설정 정보 ----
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
    Sender sender() {
        return new SmsSender();
    }
}

// ---- 약속 (5단계와 같음) ----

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
        Step6Main.print(Step6Main.SMS, to, message);
    }
}

class KakaoSender implements Sender {
    @Override
    public void send(String to, String message) {
        Step6Main.print(Step6Main.KAKAO, to, message);
    }
}

// ---- 서비스 (5단계와 같음) ----

class OrderService {
    private final Sender sender;

    OrderService(Sender sender) {
        this.sender = sender;
    }

    void complete(String customer) {
        sender.send(customer, Step6Main.ORDER_DONE);
    }
}

class PaymentService {
    private final Sender sender;

    PaymentService(Sender sender) {
        this.sender = sender;
    }

    void pay(String customer) {
        sender.send(customer, Step6Main.PAYMENT_DONE);
    }
}
