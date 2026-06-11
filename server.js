const express = require('express');
const path = require('path');
const fs = require('fs');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// Fallback high-quality responses if GEMINI_API_KEY is not set or fails
const getSimulatedResponse = (question) => {
    const q = question.toLowerCase();
    if (q.includes('에스크로') || q.includes('안전') || q.includes('믿을')) {
        return "🛡️ **금방모아 안심 분산 에스크로 시스템 안내**\n\n금방모아는 국내 최고의 금 신뢰도를 지닌 **한국금거래소 연계** 99.99% 실물 순금을 확보하는 자회사 공급망 보증 체계를 가지고 있습니다.\n\n매월 납입금액이 에크스로 계좌에 적립되는 즉시 **모바일 금 소유권 보증서(Certificate)**가 실시간 디지털 발행되어 멤버 이탈이나 대금 연체 리스크를 원천 차단합니다. 계약 불이행 시에는 에스크로 담보로 전액 보정 성환받으실 수 있습니다.";
    }
    if (q.includes('은행') || q.includes('적금') || q.includes('비교') || q.includes('나아')) {
        return "📊 **금방모아 계모임 vs 일반 은행 적금 비교**\n\n1. **가치 보존**: 종이 화폐 가치는 인플레이션으로 하락하는 반면, 실물 순금은 대표적 인플레이션 헤지 수단으로 자산 방어에 강력합니다.\n2. **초기 수령자 레버리지**: 1~2번 순번은 시드머니가 다 모이지 않아도 **목표 중량의 실물 순금을 즉시 수령**하여 금값 상승기 추가 레버리지 이득(평균 연 24% 상당)을 선점합니다.\n3. **후순위 만기 보상**: 5~6번 후순위는 이율 우대 할인 혜택(연 18.4% 상당) 적용으로 은행 적금 금리보다 훨씬 저렴하게 금을 모을 수 있어 효율적입니다.";
    }
    if (q.includes('가중') || q.includes('이율') || q.includes('이유') || q.includes('순번')) {
        return "🪙 **순번별 불입금 가중량 이율 공식 안내**\n\n금방모아는 전통 '계'의 합리성을 수학적으로 완성하기 위해 **시세 연동형 가중 이율 알고리즘**을 사용합니다.\n\n- **선순위 (1~2번)**: 돈을 먼저 타서 활용하거나 실물금을 즉시 가져가므로, 기다려 준 타 멤버들에게 그 대가로 미량 더 얹어 납부합니다 (이자 가중 지출).\n- **후순위 (5~6번)**: 오랜 기간 자금을 불입하며 대기해 주었으므로, 보상 차원에서 훨씬 경감된 할인율(가중치 할인)로 훨씬 싸게 최종 순금을 가집니다.\n\n이 구조 덕분에 어느 번호를 고르더라도 각각 레버리지 이득 혹은 압도적인 금리 할인 혜택으로 균형 있는 상생 금융이 완성됩니다.";
    }
    return `✨ **금방모아 AI 금테크 비서의 제안**\n\n요청하신 "${question}" 질문에 대해 안내해 드립니다. 금방모아는 99.99% 실물 순금 시세를 분산 계산하는 특허식 정산 플랫폼입니다.\n\n- **순금 시세**: 3.75g(1돈) 당 실시간 국제/국내 시세를 매칭하여 정산 편차를 제거합니다.\n- **결제 편의**: 신용카드 결제, CMS 원클릭 자동자동납부, 그리고 USDT(테이블코인) 스마트 계약을 복합 호환하여 전 세계 어디서든 동반 정산에 투입될 수 있습니다.\n- **안심 보증**: 모든 계약 참여액은 제1금융권 수탁 및 실물금 보관소 즉각 실사로 완전 보호됩니다.\n\n더 상세한 개설 상담 및 시뮬레이터 실증을 원하시면 상단의 '모집/체험 시큐레이터' 탭을 구동해 주세요!`;
};

// Gemini API REST Endpoint
app.post('/api/chat', async (req, res) => {
    const { message } = req.body;
    if (!message) {
        return res.status(400).json({ error: 'Message is required' });
    }

    const apiKey = process.env.GEMINI_API_KEY || '';
    if (!apiKey || apiKey === 'MY_GEMINI_API_KEY') {
        console.log('[AI Studio Web] Using simulated Gemini model response (Key not supplied / fallback)');
        return res.json({ response: getSimulatedResponse(message) });
    }

    try {
        console.log('[AI Studio Web] Sending request to Gemini REST API...');
        const response = await fetch(
            `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey}`,
            {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    contents: [
                        {
                            parts: [
                                {
                                    text: `너는 실시간 순금 시세 연동 스마트 에스크로 금 계모임 플랫폼 '금방모아'의 수석 AI 자문 비서이다.
사용자가 다음과 같이 사이트에서 질문을 올렸다. 다음의 금방모아 철학 및 아키텍처 규칙에 따라 아주 정중하고 설득력 높은 어조의 한국어로 답변해 주어라:

[금방모아 플랫폼 특장점]
1. 누적 안심 거래금: ₩1,845,910,200 (실물 보관 순금 약 15,480g, 324개 모임 활성 운영 중)
2. 시세 연동형 가중 이율 배정 규칙:
   - 선순위(1~3번)는 금을 빨리 타서 실물로 수령하거나 활용하는 이점(연 약 24%에 달하는 가치 레버리지 선점)을 얻는 대신 가중 불입금을 미세하게 더 냄.
   - 후순위(5~6번)는 대기하는 고충을 보상받기 위해 파격적인 할인율 우대 혜택(연 18.4% 상당 할인)을 받아 더 저렴하게 최종 순금을 소유함.
3. 100% 안전 에스크로 보증: 한국금거래소 연계 99.99% 실물 순금 즉각 매칭 및 모바일 금소유 보증서 실시간 발행.
4. 다중 결제 결제 편의: 은행 CMS 입금, 신용카드, USDT(스테이블코인) 정산 지원.

사용자의 질문: "${message}"

비서로서 품격있고 정교하게 마크다운 형식으로 보기 좋게 답변해라.`
                                }
                            ]
                        }
                    ]
                })
            }
        );

        if (!response.ok) {
            const errBody = await response.text();
            console.error('[AI Studio Web] Gemini REST failed:', response.status, errBody);
            return res.json({ response: getSimulatedResponse(message) });
        }

        const data = await response.json();
        const apiResponseText = data?.candidates?.[0]?.content?.parts?.[0]?.text;

        if (apiResponseText) {
            return res.json({ response: apiResponseText });
        } else {
            return res.json({ response: getSimulatedResponse(message) });
        }
    } catch (err) {
        console.error('[AI Studio Web] Gemini Proxy Error:', err);
        return res.json({ response: getSimulatedResponse(message) });
    }
});

app.listen(PORT, '0.0.0.0', () => {
    console.log(`🚀 Geumbangmoa Web Server is successfully running at http://0.0.0.0:${PORT}`);
});
