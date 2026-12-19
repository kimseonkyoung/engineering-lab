# equals_hashcode_contract — equals·hashCode 계약

- 날짜 / Date: 2026-12-18 ~ 2026-12-19 (닫음)
- 사다리: J1 객체·상속 ([`LADDER.md`](../../LADDER.md)), 대기열 1a
- 환경 / Env: 결과 표는 이 저장소 작업 환경(openjdk version "21.0.13.1" 2026-11-17)에서 실행. 본인은 집에서 1단계를 직접 치고 돌림 (아래 "놓친 것" 참고)

## 문제

회원 프로그램에서 같은 회원이 두 번 들어가는 버그가 났다.

1. 같은 `id`의 `Member` 두 개를 `HashSet`에 넣으면 1개만 남아야 한다.
2. `HashMap<Member, Integer>`에 넣은 값을 새로 만든 같은 `id`의 `Member`로 꺼낼 수 있어야 한다.

`Member`를 네 단계로 바꿔 가며 확인한다. 코드: [`EqualsHashCodeContract.java`](EqualsHashCodeContract.java)

## 결과

| 단계 | `Member` | `a.equals(b)` | hashCode 같음 | `set.size()` | `map.get(새 a1)` |
|---|---|---|---|---|---|
| 1 | 둘 다 재정의 안 함 | false | false | 2 | null |
| 2 | `equals`만 (id 기준) | **true** | **false** | **2** | **null** |
| 3 | 둘 다 (id 기준) | true | true | **1** | **100** |

4단계 (3단계 `Member`, `set.add(a)` 뒤에 `a.id = "a2"`):

```
넣을 때 hashCode : 3056     ← "a1" = 97×31 + 49
바꾼 뒤 hashCode : 3057     ← "a2"
contains(a)      : false
remove(a)        : false
size             : 1
돌면서 찾으면    : a2 (안에는 있음)
```

예측(본인): 1단계 `size` 2 — 맞음("다른 해시에 저장되기 때문"). 4단계 `contains` false — 맞음.

## 분석

**1단계 — 기본은 "같은 객체인가".** `Object.equals`는 `return this == obj;` 한 줄이고, `Object.hashCode`는 객체마다 따로 붙는 값이다. 내용(`id`, `name`)이 같아도 `new`를 두 번 했으니 다른 객체다. 조상 `Object`는 둘 다 같다 — 다른 건 인스턴스다.

**2단계 — `equals`가 참이어도 소용없다.** `HashSet.add`(안에서 `HashMap.put`)는 ① `hashCode`로 칸을 고르고 ② 그 칸 안에서 "저장된 hash가 같고 `equals`가 참"인 것을 찾는다. `hashCode`가 다르면 다른 칸을 보므로 `equals`는 불리지도 않는다.

**3단계 — 같은 기준으로 둘 다.** `hashCode`가 `id.hashCode()`를 돌려주면, `String.hashCode`는 글자로 계산하므로(`h = 31*h + c`) 객체가 달라도 `"a1"`이면 항상 3056이다. 같은 칸에 가고 `equals`도 참이라 두 번째 `add`는 "이미 있다"로 넣지 않는다 → 1개.

**4단계 — 넣은 뒤 기준 필드를 바꾸면 있는데 못 찾는다.** 넣을 때는 3056으로 0번 칸에 들어갔다. `id`를 바꾸면 `hashCode`가 3057로 다시 계산돼 1번 칸을 찾는다. 같은 칸이었어도 `Node`에 저장된 `final int hash`(3056)와 달라 `equals`까지 가지 못한다. `remove`도 실패하니 `size`는 1 그대로 — 메모리 누수이고, 같은 회원을 다시 넣으면 중복이 생긴다. 에러 없이 조용히 틀린다.

**3단계 `size` 1과 4단계 `size` 1은 뜻이 다르다.** 3단계는 중복을 걸러서 1개(정상), 4단계는 지우려다 못 지워서 1개(고장). `size()`는 칸을 찾아가지 않고 내부 카운터만 돌려준다.

## 배운 것

1. **"무엇이 같으면 같은 것인가"는 개발자가 정한다.** `Object`는 "같은 객체인가"만 준다. 키로 쓸 클래스는 직접 재정의한다(`String`, `Integer`는 이미 내용 기준으로 재정의돼 있음).
2. **계약: `equals`가 참이면 `hashCode`도 같아야 한다.** 반대는 아니다 — `"Aa"`와 `"BB"`는 둘 다 2112(해시 충돌). 그래서 `HashMap`은 마지막에 `equals`로 한 번 더 확인한다.
3. **둘은 같은 필드로, 항상 같이 재정의한다.** 기준 필드는 도메인이 정한다(회원이면 바뀌지 않는 `id`). IDE 자동 생성, 롬복 `@EqualsAndHashCode`, `Objects.hash(...)`.
4. **기준 필드는 불변(`final`)으로.** `String`·`Integer`가 불변인 이유 중 하나가 키로 안전하게 쓰기 위해서다.
5. **실무 함정 — JPA 엔티티.** 저장 전 `id`가 `null`이었다가 저장 후 값이 생기면 4단계와 같은 일이 난다 → SP3에서 다시.

## 놓친 것

- 집에서 친 1단계 출력이 `a.equals(b) = true`, `map.get = 김`으로 나왔다. 이 코드로는 나올 수 없는 값(`Object.equals`는 `==`, 지도에는 `100`을 넣음)이라 두 줄을 다르게 친 것으로 보인다(예: `a.name.equals(b.name)`, `map.put(a, a.name)`). 실제로 친 줄은 확인 못 함. 누적 기록의 반복 유형 "판정이 질문과 다른 것을 잰다"와 같은 갈래일 수 있다.

## 관련

- 대기열 22 `hashmap_internals` (칸·충돌·트리화), 24 `fail_fast_iterator`
- 코테 저장소 `section05_hash` 연습 0~3 (같은 날 `HashMap` 기본)
