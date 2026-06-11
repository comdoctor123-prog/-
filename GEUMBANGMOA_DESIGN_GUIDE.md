# 🎨 금방모아 (Geumbangmoa) — 디자인 시스템 및 UI/UX 스펙 가이드 (Design System Guide)

이 문서는 실시간 순금 시세 연동형 스마트 에스크로 금 계모임 플랫폼 **'금방모아'**의 디자인 철학, 칼라 팔레트, 타이포그래피, 적응형 레이아웃 및 UX 디테일을 체계적으로 담은 **공식 디자인 스펙 문서**입니다.

---

## 1. 디자인 철학 & 비전 (Design Philosophy)

금 계모임이라는 한국 전통의 금융 사적 계약 모델에 현대 금융의 온체인(On-chain) 안전 장치 및 실시간 시세 분산 계산식을 유연하게 결합하였습니다.

*   **Trust & Reliability (신뢰성)**: 전통 재화인 '순금(99.99%)'의 실물 보증 신뢰감을 투명하게 표현하기 위해 신뢰성 높은 **Deep Navy** 바탕에 깨끗하고 청량한 **Glacial Sky Blue**를 포인트 컬러로 설정하였습니다.
*   **Vibrant & Modern UI (현대적 감각)**: 어둡고 올드한 아날로그 골드 느낌 대신, 트렌디하고 활력 넘치는 디지털 자산 느낌의 모던 플랫(Material 3) 테마를 적극 채택했습니다.
*   **Intuitive Hierarchy (명확한 정보 위계)**: 복잡한 수학적 금 분담 계산 상태를 사용자가 한눈에 훑어볼 수 있도록 카드, 테두리, 배지, 진척률 인디케이터를 입체적으로 결합했습니다.

---

## 2. 컬러 시스템 (Color Palette)

Material 3 기반의 시각 체계 및 사용 목적에 호응하기 위해 커스텀 매핑된 고유 색상표입니다.

### 2.1 메인 코어 테마 (Core App Palette)

| 색상 항목 | 헥사 코드 (HEX) | 대표적 사용처 / visual role |
| :--- | :--- | :--- |
| **ThemeBackground** | `#F2F9FD` | 앱 전체 화면 배경 (Soft ice-blue, 눈의 피로를 최소화하는 빙하색) |
| **ThemeOnBackground** | `#111D25` | 타이틀 헤딩, 볼드 텍스트, 메인 아이디 및 주요 콘텐츠 다이얼로그 폰트 |
| **ThemeCardBg** | `#FFFFFF` | 정보 묶음 카드 배경 (Polar White, 배경과 명확히 구분되는 화이트 입체 카드) |
| **ThemeCardBorder** | `#D4E7F5` | 각 카드 및 리스트의 미려한 경계 테두리선 (Clean outline) |
| **ThemeTextMuted** | `#56687A` | 서브 캡션, 비활성 텍스트, 약관 상세 내용, 도움말 글꼴 (Steel-slate) |
| **ThemePrimaryAccent** | `#1EA6F4` | 메인 액션 버튼(FAB), 강조 뱃지, 진척 지표, 링크 스위치 (Vibrant Blue) |

### 2.2 어시스턴트 & 장치 테마 (Supportive Palette)

| 색상 항목 | 헥사 코드 (HEX) | 대표적 사용처 / visual role |
| :--- | :--- | :--- |
| **ThemePeachContainer** | `#E1F5FE` | 강조 컨테이너 배경 (Light water sky blue) |
| **ThemeOnPeach** | `#003D66` | 강조 컨테이너 내 볼드 가이드 문구, 다이얼로그 텍스트 |
| **ThemeAvatarBg** | `#CAEBFD` | 계원들의 칭호 원형 아바타 기본 배경색 |
| **ThemeDarkCardBg** | `#112530` | 대시보드 금 가격 전광판용 블랙/다크 네이비 슬래이트 카드색 |
| **GreenTreasure** | `#00B058` | 순금 시세 상승 상태 지표, 배송 완료 마크, 성공 정산 처리 완료 인디케이터 |

### 2.3 Web3 및 스테이블코인 연동 컴포넌트 (Stablecoin Purple Palette)

USDT 및 디지털 원화 계좌를 표현할 때 사용되는 지지 성향의 헬퍼 보라색 칼라입니다.

*   **ThemeStablecoinBg**: `#F1E8FF` (초경량 파스텔 퍼플 연동 카드 투명감)
*   **ThemeStablecoinBorder**: `#D5C6F0`
*   **ThemeStablecoinAccent**: `#6750A4` (메인 Web3 트랙 스위치 및 이더리움/폴리곤 테마)

---

## 3. 화면 그리드 및 타이포그래피 체계

### 3.1 8dp 밀도 그리드 (Metrics & Density)
*   **가장자리 여백 (Edge Padding)**: 모바일 단말 좌우 에지 마진은 **16.dp**로 일정하게 정돈하되, 스크린 안쪽 레이아웃 및 카드 내부 패딩은 **12.dp ~ 16.dp**로 통일하여 시선 분산을 최소화합니다.
*   **내부 컴포넌트 간격**: 세로 컴포넌트 간 간격은 `spacedBy(8.dp)` 또는 `Spacer(modifier = Modifier.height(16.dp))` 패턴을 규칙적으로 활용하여 탁 트인 느낌(**Negative Space**)을 자아냅니다.
*   **터치 타겟 스케일링**: 모든 클릭 감지 행(Row 클릭, 스위치, 체크박스 등)은 최소 **48.dp** 이상의 터치 유효 면적을 확보해 오동작을 배지합니다.

### 3.2 타이포그래피 (Typography Hierarchy)

*   **Display Header**: `fontSize = 18.sp ~ 22.sp`, `FontWeight.Bold` 
    *   화면 헤더 및 모임 성격 판단을 위한 최상위 명칭에 적용.
*   **Sub Header / Active Items**: `fontSize = 13.sp ~ 15.sp`, `FontWeight.Bold` 또는 `FontWeight.Medium`
    *   개별 멤버의 순번 번호, 변동 월 실 수령액 표기 등에 가독성 배치.
*   **Body & Captions**: `fontSize = 11.sp ~ 12.sp`, `FontWeight.Normal`, `lineHeight = 14.sp ~ 16.sp`
    *   세부 설명 및 수수료/에스크로 상세 약관 문구 설명에 적용.
*   **Micro Legends**: `fontSize = 9.sp ~ 10.sp`, `FontWeight.Bold` (강조형)
    *   시세연동 지표, 가중치 여부 설명 문맥 뱃지에 고밀도 배치.

---

## 4. UI 컴포넌트 디자인 가이드 (Core Components UI)

### 4.1 런처 아이콘 (Adaptive Launcher Icon)
*   **개선 사항 완결**: 이전에 존재하던 좌우 흰 여백 짤림 및 글꼴 왜곡을 극복하기 위해, 안드로이드 8.0 이상에 맞춰 **Adaptive Launcher Icon**을 XML 벡터형식으로 전면 보강했습니다.
*   **배경 벡터 (`ic_launcher_background.xml`)**: 순수 백색(`#FFFFFF`)으로 충진하여 화면이 둥글게 잘리거나 여러 테마 마스크 형태에서도 어긋나지 않는 시각적 편안함을 부여합니다.
*   **전경 벡터 (`ic_launcher_foreground.xml`)**: 금방모아 메인 로고 자산(`ic_geumbangmoa_logo`)을 화면 정중점(`gravity="center"`)에 두고 폭과 높이 비율을 왜곡 없이 가독성 높게 조정하였습니다.

### 4.2 안전 에스크로 체크 상자 (Agreement UX)
*   **구조**: `Checkbox` + `Text` 조합의 수평 정렬 `Row`.
*   **작동**: 텍스트나 체크박스 어떤 영역을 가볍게 탭하더라도 전체 바운더리 clickable 동작이 상호 작용하여 토클이 매끄럽습니다. 동의하지 않은 상태(`agreeToTerms = false`)에서는 개설 버튼이 기분 좋은 시각적 흐린 그레이 형태로 비활성화됩니다.

### 4.3 리얼타임 시세 연동 그래프 / 전광판 (Gold Ticker Console)
*   매월 변동하는 한국금거래소 도매 가격을 사용자가 직접 시뮬레이션할 수 있게 슬라이더형 컨트롤을 배치하였습니다.
*   변동된 시세에 맞춰 개별 원들이 즉각적인 UI 리컴포지션(Recomposition)을 거쳐 이질감 없이 변화합니다.

---

## 5. 테스팅 및 품질 검증 사양

본 가이드라인 스펙의 레이아웃 충실성 및 버튼 작동 렌더링 무결성을 체크하기 위해 로컬 JVM에서 실행 가능한 Roborazzi 및 Robolectric 스냅샷 테스트 파이프라인이 정상 구축 및 통과되어 있습니다.
