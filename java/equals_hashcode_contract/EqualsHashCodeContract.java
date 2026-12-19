import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 1a 실험 (J1): equals·hashCode 계약.
 * 같은 id의 회원 두 명을 HashSet·HashMap에 넣고, Member를 네 단계로 바꿔 가며 본다.
 *
 * 1단계: 둘 다 재정의 안 함        → Object 기본 (같은 객체인가)
 * 2단계: equals만 재정의 (id 기준)  → hashCode가 달라 다른 칸을 봄
 * 3단계: 둘 다 재정의 (id 기준)     → 정상
 * 4단계: 3단계 + 넣은 뒤 id를 바꿈  → 있는데 못 찾고 못 지움
 */
public class EqualsHashCodeContract {

    // 1단계
    static class PlainMember {
        String id;
        String name;
        PlainMember(String id, String name) { this.id = id; this.name = name; }
    }

    // 2단계
    static class EqualsOnlyMember {
        String id;
        String name;
        EqualsOnlyMember(String id, String name) { this.id = id; this.name = name; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof EqualsOnlyMember)) return false;
            return id.equals(((EqualsOnlyMember) o).id);
        }
    }

    // 3·4단계 (4단계를 보이려고 id를 final로 두지 않음 — 실무에서는 final)
    static class FullMember {
        String id;
        String name;
        FullMember(String id, String name) { this.id = id; this.name = name; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof FullMember)) return false;
            return id.equals(((FullMember) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);   // id.hashCode()와 같음, null이면 0
        }
    }

    public static void main(String[] args) {
        System.out.println("== 1단계: 둘 다 재정의 안 함");
        check(new PlainMember("a1", "김"), new PlainMember("a1", "김"), new PlainMember("a1", "김"));

        System.out.println("== 2단계: equals만 재정의");
        check(new EqualsOnlyMember("a1", "김"), new EqualsOnlyMember("a1", "김"), new EqualsOnlyMember("a1", "김"));

        System.out.println("== 3단계: 둘 다 재정의");
        check(new FullMember("a1", "김"), new FullMember("a1", "김"), new FullMember("a1", "김"));

        System.out.println("== 4단계: 넣은 뒤 id를 바꿈");
        FullMember a = new FullMember("a1", "김");
        Set<FullMember> set = new HashSet<>();
        set.add(a);
        System.out.println("넣을 때 hashCode : " + a.hashCode());
        a.id = "a2";
        System.out.println("바꾼 뒤 hashCode : " + a.hashCode());
        System.out.println("contains(a)      : " + set.contains(a));
        System.out.println("remove(a)        : " + set.remove(a));
        System.out.println("size             : " + set.size());
        System.out.println("돌면서 찾으면    : " + set.iterator().next().id + " (안에는 있음)");
    }

    static <T> void check(T a, T b, T lookupKey) {
        System.out.println("a == b           : " + (a == b));
        System.out.println("a.equals(b)      : " + a.equals(b));
        System.out.println("hashCode 같음    : " + (a.hashCode() == b.hashCode()));

        Set<T> set = new HashSet<>();
        set.add(a);
        set.add(b);
        System.out.println("set.size()       : " + set.size());

        Map<T, Integer> map = new HashMap<>();
        map.put(a, 100);
        System.out.println("map.get(새 a1)   : " + map.get(lookupKey));
    }
}
