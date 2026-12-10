package step5;

/*
 * 단계 5: 조립을 팩토리로 (토비 1.4 — 오브젝트 팩토리와 제어의 역전)
 *
 * 구조: 서비스와 Sender는 4단계와 같다.
 *       "무엇을 만들고 누구에게 끼울지"를 main에서 NotifierFactory로 옮겼다.
 *       main은 팩토리가 돌려준 완성된 서비스를 받아 쓰기만 한다.
 *
 * [발송 수단 교체 기록: 문자 → 카카오]
 * | 고친 파일                  | NotifierFactory 하나 (sender() 메소드의 return 한 줄) |
 * | 서비스·main에서 고친 줄 수 | 0                                                       |
 * | 발송 수단을 만드는 코드    | sender() 한 곳 (두 서비스 메소드가 함께 부른다)          |
 * | main이 아는 클래스         | NotifierFactory, OrderService, PaymentService           |
 * |                            | (4단계: OrderService, PaymentService, SmsSender, KakaoSender) |
 * | 이 단계의 단점             | 팩토리를 내가 직접 만들고 호출한다. 부를 때마다 새 객체가 생기고, |
 * |                            | 생명주기 관리도 없다 → 토비 1.5 스프링 컨테이너         |
 *
 * 제어의 역전: 서비스는 자기가 쓸 Sender를 고르지도 만들지도 않는다.
 * 그 결정권이 팩토리 한 곳에 있다. main도 조립하지 않고 받아 쓰기만 한다.
 */
public class Step5Main {

    static final String STEP = "[단계 5]";
    static final String RECIPIENT = "고객";
    static final String ORDER_DONE = "주문이 완료되었습니다";
    static final String PAYMENT_DONE = "결제가 완료되었습니다";
    static final String SMS = "[문자]";
    static final String KAKAO = "[카카오]";

    public static void main(String[] args) {
        NotifierFactory factory = new NotifierFactory();

        // main에는 new ...Sender()가 한 번도 나오지 않는다
        factory.orderService().complete(RECIPIENT);
        factory.paymentService().pay(RECIPIENT);
    }

    static void print(String channel, String to, String message) {
        System.out.println(STEP + " " + channel + " " + to + " / " + message);
    }
}

// ---- 팩토리: 생성과 관계 설정의 책임을 한 곳에 모은다 ----

class NotifierFactory {

    OrderService orderService() {
        return new OrderService(sender());      // 서비스를 돌려준다 (발송 수단이 아니라)
    }

    PaymentService paymentService() {
        return new PaymentService(sender());
    }

    Sender sender() {                           // 발송 수단을 만드는 곳은 여기 하나뿐
        return new SmsSender();                 // 카카오로 바꾸려면 이 줄만: return new KakaoSender();
    }
}

// ---- 약속 (4단계와 같음) ----

interface Sender {
    void send(String to, String message);
}

class SmsSender implements Sender {
    @Override
    public void send(String to, String message) {
        Step5Main.print(Step5Main.SMS, to, message);
    }
}

class KakaoSender implements Sender {
    @Override
    public void send(String to, String message) {
        Step5Main.print(Step5Main.KAKAO, to, message);
    }
}

// ---- 서비스 (4단계와 같음): 구현 클래스 이름이 한 번도 나오지 않는다 ----

class OrderService {
    private final Sender sender;

    OrderService(Sender sender) {
        this.sender = sender;
    }

    void complete(String customer) {
        sender.send(customer, Step5Main.ORDER_DONE);
    }
}

class PaymentService {
    private final Sender sender;

    PaymentService(Sender sender) {
        this.sender = sender;
    }

    void pay(String customer) {
        sender.send(customer, Step5Main.PAYMENT_DONE);
    }
}
