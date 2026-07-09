package com.mysterygame.casefile.repository;

import com.mysterygame.casefile.entity.ChoiceKey;
import com.mysterygame.casefile.model.CaseScenario;
import com.mysterygame.casefile.model.ScenarioAnswer;
import com.mysterygame.casefile.model.ScenarioChoice;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class CaseCatalog {
    private final Map<String, CaseScenario> cases = Map.of(
        "case-001",
        new CaseScenario(
            "case-001",
            "서교동 밀실 사망 사건",
            "비 내리던 금요일, 잠긴 작업실에서 발견된 큐레이터",
            "서울 마포구 서교동, 지하 전시 준비실",
            "2026.07.03 22:40",
            "초급",
            List.of(
                "/cases/case-001/01-cover.png",
                "/cases/case-001/02-summary.png",
                "/cases/case-001/03-suspects.png",
                "/cases/case-001/04-clues-1.png",
                "/cases/case-001/05-clues-2.png",
                "/cases/case-001/06-answer.png"
            ),
            "소규모 전시 개막 전날 밤, 큐레이터 한도윤이 작업실 안에서 숨진 채 발견됐다. 출입문은 안쪽 걸쇠가 걸려 있었고, 창문은 환기창 하나뿐이었다.",
            List.of(
                "피해자의 휴대폰에는 22:17에 계약서 위치를 암시하는 예약 문자 초안이 저장되어 있었다.",
                "작업실 문 아래 틈에서 검은색 낚싯줄 조각이 발견됐다.",
                "피해자의 손목에는 최근 생긴 압박 흔적이 있었다.",
                "CCTV에는 22:31에 문손잡이가 바깥쪽에서 미세하게 움직인 장면이 잡혔다.",
                "조명 레일 위 전시용 자석 클립 하나가 바닥으로 떨어져 있었다."
            ),
            Map.of(
                ChoiceKey.suspect,
                List.of(
                    new ScenarioChoice("gallery-owner", "박민재", "갤러리 대표. 피해자와 수익 배분 문제로 다툼이 있었다."),
                    new ScenarioChoice("assistant", "윤서하", "전시 보조. 마지막으로 피해자와 커피를 마신 인물이다."),
                    new ScenarioChoice("artist", "강이준", "참여 작가. 계약 파기를 두고 피해자에게 항의했다.")
                ),
                ChoiceKey.method,
                List.of(
                    new ScenarioChoice("poisoned-coffee", "독이 든 커피", "커피에 약물을 넣어 피해자를 의식 불명 상태로 만들었다."),
                    new ScenarioChoice("thread-latch", "낚싯줄로 걸쇠 조작", "문틈으로 낚싯줄을 빼내 안쪽 걸쇠를 잠긴 것처럼 만들었다."),
                    new ScenarioChoice("hidden-vent", "환기창 침입", "작은 환기창을 통해 들어가고 나왔다.")
                ),
                ChoiceKey.motive,
                List.of(
                    new ScenarioChoice("revenue", "수익 배분 은폐", "횡령 정황이 담긴 계약서를 빼앗기 위해 범행했다."),
                    new ScenarioChoice("revenge", "작품 훼손 복수", "피해자가 작품을 훼손했다고 믿어 앙심을 품었다."),
                    new ScenarioChoice("promotion", "승진 경쟁", "피해자의 자리를 차지하기 위해 사건을 꾸몄다.")
                ),
                ChoiceKey.evidence,
                List.of(
                    new ScenarioChoice("magnet-scratch", "자석 클립의 긁힌 자국", "걸쇠와 같은 높이에 긁힌 금속 흔적이 남아 있었다."),
                    new ScenarioChoice("phone-draft", "예약 문자 초안", "피해자가 금고 위치를 알리려 했다는 정황이다."),
                    new ScenarioChoice("wet-shoes", "젖은 운동화", "복도 입구에 남은 빗물과 같은 성분이 검출됐다.")
                )
            ),
            new ScenarioAnswer("gallery-owner", "thread-latch", "revenue", "magnet-scratch")
        )
    );

    public Optional<CaseScenario> findById(String caseId) {
        return Optional.ofNullable(cases.get(caseId));
    }
}
