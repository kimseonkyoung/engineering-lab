package step6;

/*
 * 단계 6: 스프링 컨테이너로 조립하기 (토비 1.5 — 스프링의 IoC)
 *
 * 출발점: 5단계 코드(step5/Step5Main.java)를 그대로 복사하고 패키지·클래스 이름만 바꿨다.
 * 아래 [과제 1~6]을 직접 채운다. 서비스와 Sender 구현의 동작은 바꾸지 않는다.
 *
 * ── 예측 (12/11, 1.5를 읽은 뒤 · 실행 전, 본인) ──
 * P1. getBean("orderService")를 두 번 꺼내면 같은 객체인가 → 같다
 * P2. 실행하는 동안 SmsSender는 몇 번 만들어지나        → 1번
 * P3. @Configuration만 지우면 SmsSender는 몇 번 만들어지나 → ___번  (과제 6 전에 숫자로 채울 것)
 *
 * ── 판정 기준 ──
 * R1. order1 == order2            ⇔ P1
 * R2. SmsSender.created == 1      ⇔ P2
 * R3. (본인 작성)                  ⇔ P3
 */

// [과제 1] 스프링 애노테이션 import 추가
//          (ApplicationContext, AnnotationConfigApplicationContext, Bean, Configuration)

public class Step6Main {

    static final String STEP = "[단계 6]";
    static final String RECIPIENT = "고객";
    static final String ORDER_DONE = "주문이 완료되었습니다";
    static final String PAYMENT_DONE = "결제가 완료되었습니다";
    static final String SMS = "[문자]";
    static final String KAKAO = "[카카오]";

    public static void main(String[] args) {
        // 5단계: 팩토리를 내가 직접 만들고 메서드를 직접 불렀다
        NotifierFactory factory = new NotifierFactory();
        factory.orderService().complete(RECIPIENT);
        factory.paymentService().pay(RECIPIENT);

        // [과제 2] 위 세 줄을 지우고, NotifierFactory를 설정 정보로 쓰는 컨테이너(context)를 만든다

        // [과제 3] context에서 꺼낸다
        //          - "orderService" 빈을 두 번 꺼내 order1, order2에 담는다
        //          - "paymentService" 빈을 꺼내 pay에 담는다
        //          - order1.complete(RECIPIENT), pay.pay(RECIPIENT) 실행

        // [과제 5] 판정
        //          - order1 == order2 결과와 SmsSender 생성 횟수를 출력
        //          - check(..., "R1 ...") , check(..., "R2 ...") 두 줄 작성

        // [과제 6] @Configuration 한 줄만 지우고 다시 실행한 뒤,
        //          P3 숫자로 R3 확인 코드를 직접 작성 (이때 R2는 실패해도 된다)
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
// [과제 1] 이 클래스를 스프링 설정 정보로 만든다: 클래스에 1개, 메서드 3개에 각각 애노테이션

class NotifierFactory {

    OrderService orderService() {
        return new OrderService(sender());
    }

    PaymentService paymentService() {
        return new PaymentService(sender());
    }

    Sender sender() {
        return new SmsSender();
    }
}

// ---- 약속 (5단계와 같음) ----

interface Sender {
    void send(String to, String message);
}

class SmsSender implements Sender {
    // [과제 4] 생성 횟수 세기
    //          - static int created 필드
    //          - 생성자에서 created++ 하고 "SmsSender 생성 #번호" 출력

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
