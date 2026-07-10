package com.mysterygame.config;

import com.mysterygame.casefile.entity.AnswerOption;
import com.mysterygame.casefile.entity.CaseFile;
import com.mysterygame.casefile.entity.CaseImage;
import com.mysterygame.casefile.entity.CaseSolution;
import com.mysterygame.casefile.entity.Clue;
import com.mysterygame.casefile.entity.Suspect;
import com.mysterygame.casefile.repository.AnswerOptionRepository;
import com.mysterygame.casefile.repository.CaseFileRepository;
import com.mysterygame.casefile.repository.CaseImageRepository;
import com.mysterygame.casefile.repository.CaseSolutionRepository;
import com.mysterygame.casefile.repository.ClueRepository;
import com.mysterygame.casefile.repository.SuspectRepository;
import com.mysterygame.investigation.entity.InvestigationItem;
import com.mysterygame.investigation.entity.InvestigationQuestionExample;
import com.mysterygame.investigation.repository.InvestigationItemRepository;
import com.mysterygame.investigation.repository.InvestigationQuestionExampleRepository;
import com.mysterygame.investigation.repository.PlayerQuestionRepository;
import com.mysterygame.player.repository.PlayerSessionRepository;
import com.mysterygame.submission.repository.SubmissionRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {
    private static final String CASE_001_SLUG = "case-001";

    private final CaseFileRepository caseFileRepository;
    private final CaseImageRepository caseImageRepository;
    private final SuspectRepository suspectRepository;
    private final ClueRepository clueRepository;
    private final InvestigationItemRepository investigationItemRepository;
    private final InvestigationQuestionExampleRepository investigationQuestionExampleRepository;
    private final PlayerQuestionRepository playerQuestionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final CaseSolutionRepository caseSolutionRepository;
    private final PlayerSessionRepository playerSessionRepository;
    private final SubmissionRepository submissionRepository;

    public DataSeeder(
        CaseFileRepository caseFileRepository,
        CaseImageRepository caseImageRepository,
        SuspectRepository suspectRepository,
        ClueRepository clueRepository,
        InvestigationItemRepository investigationItemRepository,
        InvestigationQuestionExampleRepository investigationQuestionExampleRepository,
        PlayerQuestionRepository playerQuestionRepository,
        AnswerOptionRepository answerOptionRepository,
        CaseSolutionRepository caseSolutionRepository,
        PlayerSessionRepository playerSessionRepository,
        SubmissionRepository submissionRepository
    ) {
        this.caseFileRepository = caseFileRepository;
        this.caseImageRepository = caseImageRepository;
        this.suspectRepository = suspectRepository;
        this.clueRepository = clueRepository;
        this.investigationItemRepository = investigationItemRepository;
        this.investigationQuestionExampleRepository = investigationQuestionExampleRepository;
        this.playerQuestionRepository = playerQuestionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.caseSolutionRepository = caseSolutionRepository;
        this.playerSessionRepository = playerSessionRepository;
        this.submissionRepository = submissionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        recreateCase001();
    }

    private void recreateCase001() {
        deleteExistingCase001();

        CaseFile caseFile = caseFileRepository.save(new CaseFile(
            CASE_001_SLUG,
            "21시 16분의 아메리카노",
            "심야 스터디카페에서 한 잔의 아메리카노를 둘러싸고 벌어진 계획 살인 사건.",
            "어려움",
            5,
            12,
            "open",
            LocalDateTime.now()
        ));

        seedImages(caseFile);
        seedSuspects(caseFile);
        seedClues(caseFile);
        seedCase001InvestigationDb(caseFile);
        seedAnswerOptions(caseFile);

        caseSolutionRepository.save(new CaseSolution(
            caseFile,
            "박도윤",
            "허위 합격 후기와 유료 멘토링 조작 자료가 공개되는 것을 막기 위해",
            """
                [
                  ["허위", "조작", "가짜", "후기"],
                  ["멘토링", "광고", "수익", "계정"],
                  ["공개", "폭로", "들키", "자료"]
                ]
                """,
            "박도윤은 허위 합격 후기와 유료 멘토링 조작 자료가 공개될 위기에 놓이자 청포도 멘솔향 전자담배 액상을 아메리카노에 섞었다. 21시 이후 비워진 C-17 쓰레기통에서 나온 액상병과 정전에도 흔들리지 않은 공부 라이브가 결정적 증거다."
        ));
    }

    private void deleteExistingCase001() {
        if (caseFileRepository.findBySlug(CASE_001_SLUG).isEmpty()) {
            return;
        }

        submissionRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        playerQuestionRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        playerSessionRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        caseSolutionRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        caseImageRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        suspectRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        clueRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        investigationQuestionExampleRepository.deleteByInvestigationItemCaseFileSlug(CASE_001_SLUG);
        investigationItemRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        answerOptionRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        caseFileRepository.findBySlug(CASE_001_SLUG)
            .ifPresent(caseFileRepository::delete);
        caseFileRepository.flush();
    }

    private void seedImages(CaseFile caseFile) {
        List<String> imageUrls = List.of(
            "/cases/case-001/01-cover.png",
            "/cases/case-001/02-summary.png",
            "/cases/case-001/03-suspects.png",
            "/cases/case-001/04-clues-1.png",
            "/cases/case-001/05-clues-2.png",
            "/cases/case-001/06-answer.png"
        );

        for (int index = 0; index < imageUrls.size(); index++) {
            caseImageRepository.save(new CaseImage(
                caseFile,
                imageUrls.get(index),
                "CASE 001 이미지 " + (index + 1),
                index + 1
            ));
        }
    }

    private void seedSuspects(CaseFile caseFile) {
        List<SuspectSeed> suspects = List.of(
            new SuspectSeed("박도윤", "대표 멘토", "스터디카페와 유료 멘토링의 얼굴 역할을 하던 인물.", "저는 그 시간에 공부 라이브를 켜고 있었습니다.", "정전에도 라이브 화면이 전혀 흔들리지 않았다."),
            new SuspectSeed("김서윤", "운영 매니저", "회원 관리와 상담실 예약을 담당했다.", "피해자와 상담 일정만 확인했습니다.", "상담실 주변에서 그의 흔적이 발견됐다."),
            new SuspectSeed("오재민", "파트타임 직원", "카운터와 출입 카드를 관리했다.", "직원카드는 늘 제자리에 걸어뒀습니다.", "직원카드 사용 기록과 진술 사이에 빈틈이 있다."),
            new SuspectSeed("이마리", "야간 청소 담당", "폐점 전 청소와 쓰레기 정리를 맡았다.", "정전 때는 복도 청소 중이었습니다.", "차단기 근처에서 청소 카트 자국이 확인됐다."),
            new SuspectSeed("최기범", "음료 납품업자", "카페 음료와 소모품을 납품했다.", "배달만 마치고 바로 나갔습니다.", "검은 우비 차림으로 로비 CCTV에 남았다.")
        );

        for (int index = 0; index < suspects.size(); index++) {
            SuspectSeed suspect = suspects.get(index);
            suspectRepository.save(new Suspect(
                caseFile,
                suspect.name(),
                suspect.role(),
                suspect.description(),
                suspect.firstStatement(),
                suspect.suspiciousPoint(),
                index + 1
            ));
        }
    }

    private void seedClues(CaseFile caseFile) {
        List<String> clues = List.of(
            "21시 16분, 피해자가 카운터에서 아이스 아메리카노를 직접 받아 간 기록이 남아 있다.",
            "피해자의 컵 뚜껑 안쪽에서는 청포도 멘솔향에 가까운 잔향이 감지됐다.",
            "21시 이후 C-17 구역 쓰레기통은 한 차례 비워졌지만, 바닥 비닐 아래에서 작은 액상병이 발견됐다.",
            "액상병 표면에서는 박도윤이 사용하던 전자담배 액상과 같은 라벨 조각이 확인됐다.",
            "박도윤은 범행 추정 시간대에 공부 라이브를 켜 두었다고 주장했다.",
            "정전이 발생한 21시 20분 전후에도 박도윤의 라이브 화면 밝기와 구도가 흔들리지 않았다.",
            "김서윤의 붉은 목도리 섬유가 상담실 소파에서 발견됐다.",
            "직원카드 V-01은 카운터에 걸려 있는 장면이 CCTV에 남아 있었다.",
            "차단기 근처에는 이마리의 청소 카트 바퀴와 같은 폭의 자국이 남아 있었다.",
            "최기범은 검은 우비를 입고 1층 로비 CCTV에 찍혔다.",
            "피해자는 허위 합격 후기와 유료 멘토링 조작 자료를 외부에 공개하려고 했다.",
            "피해자의 노트북에는 박도윤에게 보낸 '오늘 밤 자료를 공개하겠다'는 메시지 초안이 남아 있었다."
        );

        for (int index = 0; index < clues.size(); index++) {
            clueRepository.save(new Clue(
                caseFile,
                "공개 단서 " + (index + 1),
                clues.get(index),
                index + 1
            ));
        }
    }

    private void seedCase001InvestigationDb(CaseFile caseFile) {
        List<InvestigationItemSeed> items = List.of(
            item("BASIC_INFO", "사건 개요", "사건 기본 개요",
                "사건은 스타더카페 야간 운영 시간대에 발생했습니다. 접수 기록에는 21시 16분에 아이스 아메리카노 1잔이 제공된 뒤 C구역에서 이상 신고가 접수된 것으로 남아 있습니다.",
                "사건, 개요, 스타더카페, 21시16분, 아메리카노, C구역", "HIGH", 1, "LOW", 1,
                "사건 개요 알려줘", "21시 16분 사건 기본 정보 보여줘", "스타더카페 사건은 어떤 사건이야"),
            item("BASIC_INFO", "피해자", "피해자 기본 정보",
                "피해자는 스타더카페 회원으로 등록된 인물입니다. 당일 개인 노트북과 필기구를 지참했고, C-17번 좌석을 사용한 기록이 있습니다.",
                "피해자, 회원, 노트북, 필기구, C-17, 좌석", "MEDIUM", 1, "LOW", 2,
                "피해자 정보 보여줘", "피해자가 어디 앉았어", "피해자가 가지고 온 물건 있어"),
            item("BASIC_INFO", "장소 구조", "스타더카페 구역 구조",
                "매장 기록상 입구에서 카운터, A구역, B구역, C구역, 후문 복도 순서로 이동할 수 있습니다. C구역에는 C-11부터 C-20까지 좌석이 배치되어 있습니다.",
                "매장 구조, 카운터, A구역, B구역, C구역, 후문 복도, C-17", "MEDIUM", 1, "LOW", 3,
                "카페 구조 보여줘", "C구역은 어디야", "후문 복도 위치 알려줘"),
            item("BASIC_INFO", "운영 시간", "야간 운영 기록",
                "당일 야간 운영 기록에는 20시부터 22시까지 스터디 좌석 예약이 유지된 것으로 남아 있습니다. 21시 전후 직원 2명이 카운터와 매장 정리를 담당했습니다.",
                "운영 시간, 야간, 20시, 22시, 예약, 직원", "LOW", 1, "LOW", 4,
                "그날 운영 시간 알려줘", "21시 전후 직원은 몇 명이었어", "야간 운영 기록 보여줘"),
            item("BASIC_INFO", "용의자 범위", "조사 대상자 기본 범위",
                "조사 대상자는 박도윤, 김서윤, 오재민, 이마리, 최기범 5명으로 정리되어 있습니다. 각 인물은 당일 매장 또는 매장 주변 기록에 이름이 남아 있습니다.",
                "조사 대상자, 박도윤, 김서윤, 오재민, 이마리, 최기범", "LOW", 1, "LOW", 5,
                "조사 대상자 목록 보여줘", "용의자 목록 알려줘", "사건 관련 인물 누구야"),

            item("SCENE", "카운터", "카운터 음료 수령 지점",
                "카운터에는 21시 16분 음료 제공 기록이 남아 있습니다. 해당 시간대 카운터 주변에는 직원 카드 리더기와 커피머신이 작동 중이었습니다.",
                "카운터, 음료 수령, 21시16분, 카드 리더기, 커피머신", "HIGH", 1, "LOW", 6,
                "카운터 기록 보여줘", "21시 16분 카운터에서 뭐가 있었어", "음료 수령 지점 알려줘"),
            item("SCENE", "C-17 좌석", "C-17 좌석 배치",
                "C-17번 좌석은 C구역 안쪽 벽면 가까이에 있습니다. 좌석 왼쪽에는 콘센트가 있고, 오른쪽 통로는 C구역 쓰레기통 방향으로 이어집니다.",
                "C-17, 좌석, C구역, 콘센트, 통로, 쓰레기통", "HIGH", 1, "LOW", 7,
                "C-17 좌석 위치 보여줘", "피해자 좌석 주변에 뭐가 있어", "C-17에서 쓰레기통까지 동선 알려줘"),
            item("SCENE", "C구역 쓰레기통", "C구역 쓰레기통 상태",
                "C구역 쓰레기통은 21시 이후 한 차례 비워진 상태로 기록되어 있습니다. 쓰레기통 바닥 비닐 아래에서 작은 청색 병 1개가 수거되었습니다.",
                "C구역, 쓰레기통, 21시 이후, 비닐, 청색 병", "CORE", 2, "MEDIUM", 8,
                "C구역 쓰레기통 기록 보여줘", "쓰레기통에서 나온 물건 있어", "청색 병은 어디서 나왔어"),
            item("SCENE", "차단기함", "차단기함 주변 상태",
                "차단기함은 후문 복도와 창고 사이 벽면에 있습니다. 주변 바닥에는 청소 카트 바퀴와 유사한 폭의 자국이 남아 있었습니다.",
                "차단기함, 후문 복도, 창고, 바닥 자국, 청소 카트", "MEDIUM", 2, "LOW", 9,
                "차단기함 주변 보여줘", "차단기 근처 자국 있어", "후문 복도 바닥 기록 알려줘"),
            item("SCENE", "후문 복도", "후문 복도 출입 지점",
                "후문 복도는 C구역 뒤쪽 통로와 연결되어 있습니다. 출입문 옆에는 납품 물품을 임시로 놓는 선반이 있습니다.",
                "후문 복도, C구역, 출입문, 납품, 선반", "MEDIUM", 1, "LOW", 10,
                "후문 복도 구조 알려줘", "납품 선반은 어디 있어", "C구역 뒤쪽 통로 보여줘"),
            item("SCENE", "음료 픽업대", "음료 픽업대 표면 기록",
                "음료 픽업대 표면에서는 물기와 컵 홀더 자국이 확인되었습니다. 표면 촬영 시각은 21시 38분으로 기록되어 있습니다.",
                "음료 픽업대, 물기, 컵 홀더, 21시38분, 표면", "LOW", 1, "LOW", 11,
                "픽업대 사진 기록 있어", "음료 픽업대 상태 알려줘", "컵 홀더 자국 확인됐어"),
            item("SCENE", "C구역 조명", "C구역 조명 상태",
                "C구역 조명 제어 기록에는 21시 13분 40초부터 약 40초간 전압 저하 이벤트가 남아 있습니다. 매장 전체 정전 기록과는 별도 항목으로 분리되어 있습니다.",
                "C구역, 조명, 전압 저하, 21시13분40초, 40초", "CORE", 3, "HIGH", 12,
                "C구역 조명 기록 보여줘", "21시 13분 전압 기록 있어", "C구역에 조도 변화 있었어"),
            item("SCENE", "피해자 테이블", "피해자 테이블 수거물",
                "피해자 테이블에서는 컵 1개, 빨대 포장지 1개, 노트북, 필기구가 수거되었습니다. 컵은 밀봉 봉투에 담겨 검사실로 이송되었습니다.",
                "피해자 테이블, 컵, 빨대 포장지, 노트북, 필기구, 수거물", "HIGH", 1, "LOW", 13,
                "피해자 테이블에서 뭐가 나왔어", "테이블 수거물 보여줘", "컵은 어떻게 보관됐어"),

            item("SUSPECT_STATEMENT", "박도윤", "박도윤 최초 진술",
                "박도윤은 21시부터 21시 40분까지 C-17번 좌석 인근에서 공부 라이브를 진행했다고 진술했습니다.",
                "박도윤, 최초 진술, 21시, 21시40분, C-17, 공부 라이브", "MEDIUM", 1, "MEDIUM", 14,
                "박도윤 진술 보여줘", "박도윤은 뭐라고 말했어", "박도윤은 사건 시간에 어디 있었다고 했어"),
            item("SUSPECT_STATEMENT", "박도윤", "박도윤 음료 관련 진술",
                "박도윤은 당일 음료 제조를 직접 맡지 않았고, 카운터 안쪽에는 들어가지 않았다고 진술했습니다.",
                "박도윤, 음료, 제조, 카운터, 진술", "MEDIUM", 2, "MEDIUM", 15,
                "박도윤이 음료 만들었대?", "박도윤 카운터 진술 보여줘", "박도윤 음료 관련 말한 거 있어"),
            item("SUSPECT_STATEMENT", "박도윤", "박도윤 전자담배 관련 진술",
                "박도윤은 전자담배 액상을 소지하고 있었으며, 당일 사용한 액상은 개인 가방에 보관했다고 진술했습니다.",
                "박도윤, 전자담배, 액상, 개인 가방, 소지품", "HIGH", 2, "MEDIUM", 16,
                "박도윤 전자담배 진술 보여줘", "박도윤 소지품에 액상 있었어", "전자담배 액상 관련 말 있어"),
            item("SUSPECT_STATEMENT", "김서윤", "김서윤 최초 진술",
                "김서윤은 21시 전후 상담 예약표를 정리하고 있었다고 진술했습니다. 상담실 출입 시각은 별도 출입 기록에 남아 있습니다.",
                "김서윤, 최초 진술, 상담 예약표, 상담실, 출입 기록", "MEDIUM", 1, "MEDIUM", 17,
                "김서윤 진술 보여줘", "김서윤은 어디 있었다고 했어", "상담 예약표 얘기 있어"),
            item("SUSPECT_STATEMENT", "김서윤", "김서윤 피해자 관련 진술",
                "김서윤은 피해자가 자료 공개 계획을 언급한 사실을 들은 적이 있다고 진술했습니다. 구체적인 공개 시각은 알지 못했다고 덧붙였습니다.",
                "김서윤, 피해자, 자료 공개 계획, 진술, 공개 시각", "MEDIUM", 2, "MEDIUM", 18,
                "김서윤이 피해자 계획을 알고 있었어?", "김서윤 피해자 관련 진술 보여줘", "자료 공개 얘기 들은 사람 있어"),
            item("SUSPECT_STATEMENT", "김서윤", "김서윤 소지품 진술",
                "김서윤은 당일 붉은 목도리를 착용했고, 상담실 소파에 잠시 두었다고 진술했습니다.",
                "김서윤, 붉은 목도리, 소지품, 상담실, 소파", "LOW", 1, "LOW", 19,
                "김서윤 소지품 알려줘", "붉은 목도리 진술 있어", "김서윤이 상담실에 둔 물건 있어"),
            item("SUSPECT_STATEMENT", "오재민", "오재민 최초 진술",
                "오재민은 직원 카드 보관함을 점검한 뒤 카운터 주변을 정리했다고 진술했습니다.",
                "오재민, 최초 진술, 직원 카드, 보관함, 카운터", "MEDIUM", 1, "MEDIUM", 20,
                "오재민 진술 보여줘", "오재민은 직원카드에 대해 뭐라고 했어", "오재민은 어디 있었다고 했어"),
            item("SUSPECT_STATEMENT", "오재민", "오재민 직원카드 진술",
                "오재민은 직원카드 V-01이 평소 카운터 보관함에 걸려 있으며, 당일에도 보관함에 있었다고 진술했습니다.",
                "오재민, 직원카드 V-01, 보관함, 카운터, 진술", "HIGH", 2, "MEDIUM", 21,
                "V-01에 대한 오재민 말 보여줘", "직원카드 보관함 진술 있어", "오재민이 V-01을 봤대?"),
            item("SUSPECT_STATEMENT", "오재민", "오재민 정전 관련 진술",
                "오재민은 21시 13분경 C구역 조명이 짧게 어두워졌다는 보고를 받았다고 진술했습니다.",
                "오재민, 정전, C구역 조명, 21시13분, 보고", "MEDIUM", 2, "MEDIUM", 22,
                "오재민 정전 진술 보여줘", "C구역 조명 보고 받은 사람 있어", "오재민이 조명 얘기 했어"),
            item("SUSPECT_STATEMENT", "이마리", "이마리 최초 진술",
                "이마리는 21시 전후 후문 복도와 창고 앞을 청소하고 있었다고 진술했습니다.",
                "이마리, 최초 진술, 후문 복도, 창고, 청소", "MEDIUM", 1, "MEDIUM", 23,
                "이마리 진술 보여줘", "이마리는 어디 청소했어", "후문 복도 청소한 사람 있어"),
            item("SUSPECT_STATEMENT", "이마리", "이마리 청소카트 진술",
                "이마리는 청소카트를 후문 복도 벽면에 세워 두었고, 차단기함을 열지는 않았다고 진술했습니다.",
                "이마리, 청소카트, 후문 복도, 차단기함, 진술", "MEDIUM", 2, "MEDIUM", 24,
                "이마리 청소카트 진술 보여줘", "청소카트는 어디 있었어", "차단기함에 대해 이마리가 말했어"),
            item("SUSPECT_STATEMENT", "이마리", "이마리 쓰레기통 진술",
                "이마리는 21시 이후 C구역 쓰레기통을 비웠고, 바닥 비닐은 교체하지 않았다고 진술했습니다.",
                "이마리, C구역 쓰레기통, 21시 이후, 바닥 비닐, 진술", "HIGH", 2, "MEDIUM", 25,
                "이마리 쓰레기통 진술 보여줘", "C구역 쓰레기통 누가 비웠어", "바닥 비닐 교체됐어?"),
            item("SUSPECT_STATEMENT", "최기범", "최기범 최초 진술",
                "최기범은 20시 55분 전후 납품 물품을 후문 복도 선반에 두고 매장을 나갔다고 진술했습니다.",
                "최기범, 최초 진술, 20시55분, 납품, 후문 복도, 선반", "MEDIUM", 1, "MEDIUM", 26,
                "최기범 진술 보여줘", "최기범은 언제 왔어", "납품 물품 관련 진술 있어"),
            item("SUSPECT_STATEMENT", "최기범", "최기범 복장 진술",
                "최기범은 당일 검은 정비 조끼와 모자를 착용했다고 진술했습니다. 해당 복장은 로비 CCTV 기록과 함께 보관되어 있습니다.",
                "최기범, 복장, 검은 정비 조끼, 모자, 로비 CCTV", "LOW", 1, "LOW", 27,
                "최기범 복장 알려줘", "검은 정비 조끼 누구야", "최기범 CCTV랑 복장 기록 있어"),
            item("SUSPECT_STATEMENT", "최기범", "최기범 음료 자재 진술",
                "최기범은 당일 납품한 물품이 컵 홀더, 빨대, 원두 박스였고 액상류는 납품하지 않았다고 진술했습니다.",
                "최기범, 음료 자재, 컵 홀더, 빨대, 원두 박스, 액상류", "MEDIUM", 2, "MEDIUM", 28,
                "최기범 납품 품목 보여줘", "액상류 납품 기록 있어", "최기범이 가져온 물건 뭐야"),

            item("RECORD", "커피머신", "커피머신 추출 기록",
                "커피머신 기록에는 21시 16분, 직원카드 V-01로 아메리카노 1잔이 추출된 기록이 남아 있습니다.",
                "커피머신, 아메리카노, 21시16분, 직원카드, V-01, 추출 기록", "HIGH", 2, "LOW", 29,
                "커피머신 기록 보여줘", "21시 16분에 커피가 내려졌어?", "직원카드 사용 기록 있어?"),
            item("RECORD", "POS", "POS 결제 기록",
                "POS 기록에는 21시 14분 피해자 명의 포인트로 아이스 아메리카노 1잔이 주문된 내역이 있습니다. 현금 결제 내역은 없습니다.",
                "POS, 결제, 21시14분, 포인트, 아이스 아메리카노, 주문", "MEDIUM", 1, "LOW", 30,
                "POS 기록 보여줘", "피해자 음료 결제 기록 있어", "21시 14분 주문 내역 알려줘"),
            item("RECORD", "직원카드 V-01", "직원카드 V-01 사용 기록",
                "직원카드 V-01은 21시 16분 커피머신 인증에 사용된 것으로 남아 있습니다. 같은 카드의 출입문 인증 기록은 20시 48분 이후 없습니다.",
                "직원카드 V-01, 커피머신, 21시16분, 출입문 인증, 20시48분", "HIGH", 2, "LOW", 31,
                "V-01 사용 기록 보여줘", "직원카드로 커피머신 쓴 기록 있어", "V-01 출입 기록도 있어?"),
            item("RECORD", "전원 로그", "C구역 전원 로그",
                "C구역 전원 로그에는 21시 13분 40초부터 21시 14분 20초까지 전압 저하 이벤트가 기록되어 있습니다.",
                "전원 로그, C구역, 21시13분40초, 21시14분20초, 전압 저하", "CORE", 3, "HIGH", 32,
                "전원 로그 보여줘", "C구역 전압 기록 있어", "21시 13분대 전원 기록 알려줘"),
            item("RECORD", "피해자 노트북", "피해자 노트북 임시 문서",
                "피해자 노트북에는 '오늘 밤 자료를 공개하겠다'는 문장이 포함된 임시 문서가 저장되어 있습니다. 마지막 저장 시각은 20시 52분입니다.",
                "피해자 노트북, 임시 문서, 오늘 밤 자료 공개, 20시52분, 저장 시각", "HIGH", 2, "MEDIUM", 33,
                "피해자 노트북 기록 보여줘", "임시 문서 내용 있어", "20시 52분 저장된 문서 알려줘"),
            item("RECORD", "재고 장부", "음료 재고 장부",
                "음료 재고 장부에는 청포도 멘톨 향 시럽이 매장 정식 재고로 등록되어 있지 않습니다. 바닐라, 헤이즐넛, 카라멜 시럽은 등록되어 있습니다.",
                "재고 장부, 청포도 멘톨, 시럽, 바닐라, 헤이즐넛, 카라멜", "HIGH", 2, "LOW", 34,
                "음료 재고 장부 보여줘", "청포도 멘톨 시럽이 재고에 있어?", "시럽 재고 기록 알려줘"),
            item("RECORD", "청소 체크리스트", "야간 청소 체크리스트",
                "야간 청소 체크리스트에는 C구역 쓰레기통 비움 시각이 21시 24분으로 기재되어 있습니다. 차단기함 점검 항목은 공란입니다.",
                "청소 체크리스트, C구역 쓰레기통, 21시24분, 차단기함, 공란", "MEDIUM", 2, "LOW", 35,
                "청소 체크리스트 보여줘", "쓰레기통 비운 시각 알려줘", "차단기함 점검 기록 있어"),
            item("RECORD", "납품 전표", "납품 전표",
                "납품 전표에는 최기범 명의로 컵 홀더 2박스, 빨대 1박스, 원두 1박스가 기재되어 있습니다. 납품 확인 시각은 20시 57분입니다.",
                "납품 전표, 최기범, 컵 홀더, 빨대, 원두, 20시57분", "MEDIUM", 1, "LOW", 36,
                "납품 전표 보여줘", "최기범 납품 확인 시각 알려줘", "납품 물품 목록 있어"),

            item("CCTV", "1층 로비", "1층 로비 CCTV",
                "1층 로비 CCTV에는 20시 58분 검은 정비 조끼와 모자를 착용한 인물이 엘리베이터 방향으로 이동하는 장면이 저장되어 있습니다.",
                "1층 로비, CCTV, 20시58분, 검은 정비 조끼, 모자, 엘리베이터", "MEDIUM", 1, "LOW", 37,
                "1층 로비 CCTV 보여줘", "20시 58분 로비 영상 있어", "검은 정비 조끼 인물 기록 알려줘"),
            item("CCTV", "카운터", "카운터 CCTV",
                "카운터 CCTV에는 21시 16분 컵 1개가 픽업대에 놓이는 장면과 피해자가 컵을 가져가는 장면이 저장되어 있습니다.",
                "카운터 CCTV, 21시16분, 컵, 픽업대, 피해자", "HIGH", 2, "LOW", 38,
                "카운터 CCTV 보여줘", "피해자가 컵 가져가는 장면 있어", "21시 16분 픽업대 영상 알려줘"),
            item("CCTV", "C구역 통로", "C구역 통로 CCTV",
                "C구역 통로 CCTV에는 21시 17분 피해자가 C-17번 좌석 방향으로 이동하는 장면이 저장되어 있습니다. 통로 끝 조명은 일부 반사로 흐리게 기록되었습니다.",
                "C구역 통로 CCTV, 21시17분, 피해자, C-17, 조명 반사", "MEDIUM", 2, "LOW", 39,
                "C구역 통로 CCTV 보여줘", "피해자가 C-17로 이동했어?", "21시 17분 C구역 영상 있어"),
            item("CCTV", "후문 복도", "후문 복도 CCTV",
                "후문 복도 CCTV에는 21시 12분부터 21시 15분 사이 화면 일부가 물품 선반에 가려진 구간이 있습니다.",
                "후문 복도 CCTV, 21시12분, 21시15분, 물품 선반, 가림", "HIGH", 2, "MEDIUM", 40,
                "후문 복도 CCTV 보여줘", "후문 복도 영상 가린 구간 있어", "21시 12분 후문 복도 기록 알려줘"),

            item("ALIBI", "박도윤", "박도윤 위치 진술과 백업 영상",
                "박도윤은 21시부터 21시 40분까지 공부 라이브를 진행했다고 진술했습니다. 제출된 백업 영상 파일의 생성 시각은 21시 42분입니다.",
                "박도윤, 위치 진술, 공부 라이브, 백업 영상, 21시42분", "HIGH", 2, "HIGH", 41,
                "박도윤 위치 자료 보여줘", "박도윤 라이브 백업 영상 정보 있어", "박도윤은 그 시간 어디 있었다고 했어"),
            item("ALIBI", "김서윤", "김서윤 상담실 출입 기록",
                "김서윤의 상담실 출입 기록은 21시 03분 입실, 21시 22분 퇴실로 남아 있습니다. 상담실 내부 CCTV는 설치되어 있지 않습니다.",
                "김서윤, 상담실, 21시03분, 21시22분, 출입 기록", "MEDIUM", 2, "MEDIUM", 42,
                "김서윤 위치 기록 보여줘", "김서윤 상담실 출입 시간 알려줘", "상담실 내부 CCTV 있어?"),
            item("ALIBI", "오재민", "오재민 근무 단말 기록",
                "오재민의 근무 단말에는 21시 10분부터 21시 19분까지 직원 카드 목록 화면이 열려 있던 로그가 남아 있습니다.",
                "오재민, 근무 단말, 21시10분, 21시19분, 직원 카드 목록", "MEDIUM", 2, "MEDIUM", 43,
                "오재민 위치 자료 보여줘", "오재민 근무 단말 기록 있어", "직원 카드 목록 로그 알려줘"),
            item("ALIBI", "이마리", "이마리 청소 동선 기록",
                "이마리의 청소 동선표에는 21시 08분 후문 복도, 21시 21분 C구역 쓰레기통, 21시 28분 창고 앞이 기재되어 있습니다.",
                "이마리, 청소 동선, 21시08분, 후문 복도, 21시21분, C구역 쓰레기통", "MEDIUM", 2, "MEDIUM", 44,
                "이마리 동선표 보여줘", "이마리는 몇 시에 C구역 갔어", "청소 동선 기록 알려줘"),
            item("ALIBI", "최기범", "최기범 납품 이동 기록",
                "최기범의 차량 출입 기록에는 20시 50분 지하 주차장 입차, 21시 02분 출차가 남아 있습니다.",
                "최기범, 차량 출입, 20시50분, 지하 주차장, 21시02분, 출차", "MEDIUM", 1, "LOW", 45,
                "최기범 이동 기록 보여줘", "최기범 차량 출입 시간 알려줘", "최기범은 언제 나갔어"),
            item("ALIBI", "피해자", "피해자 좌석 이동 기록",
                "피해자는 21시 16분 카운터에서 컵을 받은 뒤 21시 17분 C구역 통로 CCTV에 기록되었습니다. 이후 C-17번 좌석 주변 기록이 이어집니다.",
                "피해자, 이동 기록, 21시16분, 카운터, 21시17분, C구역, C-17", "HIGH", 1, "LOW", 46,
                "피해자 이동 기록 보여줘", "피해자는 커피 받고 어디 갔어", "피해자 좌석 이동 알려줘"),

            item("COMPARISON", "C구역 전원 기록과 라이브 영상", "전원 기록과 라이브 백업 영상 대조",
                "C구역 전원 기록에는 21시 13분 40초부터 약 40초간 전압 저하가 남아 있습니다. 같은 시간대 제출된 라이브 백업 영상에서는 조도 변화가 확인되지 않습니다.",
                "전원 기록, 라이브 백업 영상, C구역, 21시13분40초, 조도 변화", "CORE", 3, "HIGH", 47,
                "전원 기록과 라이브 영상 비교해줘", "정전 시간에 라이브 화면은 어땠어", "C구역 전원 기록이랑 영상이 일치해?"),
            item("COMPARISON", "컵 성분과 청색 병", "컵 성분과 청색 병 성분 대조",
                "컵 내부 반응과 청색 병 잔여물 검사에서 모두 청포도 멘톨 계열 향 성분이 검출되었습니다. 농도 수치는 서로 다르게 기록되어 있습니다.",
                "컵 성분, 청색 병, 잔여물, 청포도 멘톨, 농도", "CORE", 3, "HIGH", 48,
                "컵이랑 청색 병 성분 비교해줘", "청포도 멘톨 성분 자료 보여줘", "컵 성분과 병 성분이 같아?"),
            item("COMPARISON", "직원카드 V-01과 보관함", "V-01 사용 기록과 보관함 화면 대조",
                "직원카드 V-01은 21시 16분 커피머신 인증에 사용되었습니다. 카운터 CCTV에는 같은 시간대 보관함 고리 부분이 컵 적재함에 가려져 있습니다.",
                "직원카드 V-01, 보관함, 커피머신 인증, 21시16분, 카운터 CCTV", "HIGH", 3, "MEDIUM", 49,
                "V-01 기록이랑 CCTV 비교해줘", "직원카드 보관함 화면 보여줘", "커피머신 인증 시점에 카드가 보였어?"),
            item("COMPARISON", "쓰레기통 기록과 청소 체크리스트", "쓰레기통 상태와 청소 기록 대조",
                "청소 체크리스트에는 C구역 쓰레기통 비움 시각이 21시 24분으로 남아 있습니다. 수거 사진에는 바닥 비닐 아래 청색 병 위치가 함께 기록되어 있습니다.",
                "쓰레기통, 청소 체크리스트, 21시24분, 수거 사진, 청색 병", "HIGH", 2, "MEDIUM", 50,
                "쓰레기통이랑 청소기록 비교해줘", "청색 병 수거 사진 있어", "쓰레기통 비운 기록과 발견 위치 알려줘"),
            item("COMPARISON", "납품 전표와 재고 장부", "납품 전표와 매장 재고 장부 대조",
                "납품 전표에는 컵 홀더, 빨대, 원두가 기재되어 있습니다. 매장 재고 장부에는 청포도 멘톨 계열 물품이 정식 재고로 등록되어 있지 않습니다.",
                "납품 전표, 재고 장부, 컵 홀더, 빨대, 원두, 청포도 멘톨", "MEDIUM", 2, "LOW", 51,
                "납품 전표랑 재고 장부 비교해줘", "청포도 멘톨 재고 기록 있어", "최기범 납품품목과 재고가 맞아?"),

            item("UNKNOWN", "청색 병 유통 경로", "청색 병 구입 경로 미확인",
                "작은 청색 병의 구입처는 확인되지 않았습니다. 병 표면 라벨 일부가 훼손되어 제조사와 제품명이 완전하게 남아 있지 않습니다.",
                "청색 병, 구입처, 유통 경로, 라벨 훼손, 제조사, 제품명", "HIGH", 2, "MEDIUM", 52,
                "청색 병 어디서 산 거야", "청색 병 제조사 확인됐어?", "청색 병 유통 경로 보여줘"),
            item("UNKNOWN", "전압 저하 원인", "C구역 전압 저하 원인 미확인",
                "C구역 전압 저하의 원인은 확정되지 않았습니다. 차단기함 외부에는 강제 개방 흔적이 기록되어 있지 않습니다.",
                "전압 저하, C구역, 원인, 차단기함, 강제 개방 흔적", "HIGH", 3, "HIGH", 53,
                "전압 저하 원인 나왔어?", "차단기함 강제 개방 흔적 있어", "C구역 전원 문제 원인 알려줘"),
            item("UNKNOWN", "후문 복도 가림 구간", "후문 복도 CCTV 가림 구간",
                "후문 복도 CCTV의 21시 12분부터 21시 15분 사이 일부 화면은 선반 물품에 가려져 있습니다. 해당 구간의 보조 영상은 확보되지 않았습니다.",
                "후문 복도, CCTV, 가림 구간, 21시12분, 21시15분, 보조 영상", "MEDIUM", 2, "MEDIUM", 54,
                "후문 복도 가린 구간 보여줘", "보조 영상 확보됐어?", "21시 12분부터 15분 후문 기록 있어")
        );

        for (InvestigationItemSeed item : items) {
            InvestigationItem saved = investigationItemRepository.save(new InvestigationItem(
                caseFile,
                item.category(),
                item.target(),
                item.title(),
                item.answer(),
                item.keywords(),
                item.importance(),
                item.spoilerLevel(),
                item.judgementRisk(),
                item.sortOrder()
            ));
            for (String example : item.examples()) {
                investigationQuestionExampleRepository.save(new InvestigationQuestionExample(saved, example));
            }
        }
    }

    private InvestigationItemSeed item(
        String category,
        String target,
        String title,
        String answer,
        String keywords,
        String importance,
        int spoilerLevel,
        String judgementRisk,
        int sortOrder,
        String... examples
    ) {
        return new InvestigationItemSeed(
            category,
            target,
            title,
            answer,
            keywords,
            importance,
            spoilerLevel,
            judgementRisk,
            sortOrder,
            List.of(examples)
        );
    }

    private void seedInvestigationItems(CaseFile caseFile) {
        List<InvestigationSeed> items = List.of(
            new InvestigationSeed(
                "인물",
                "박도현 프로필",
                "스타더카페의 음료 멘토망을 관리하던 인물이다. 사건 시간대에 공개 라이브 방송을 켜 두었다고 진술했다.",
                "박도현 음료 멘토 공개 라이브 방송 진술",
                1
            ),
            new InvestigationSeed(
                "인물",
                "김서윤 프로필",
                "회원 상담과 예약 관리 담당자다. 피해자의 상담 일정과 내부 자료 공개 계획을 알고 있었다.",
                "김서윤 상담 예약 피해자 일정 자료 공개",
                2
            ),
            new InvestigationSeed(
                "인물",
                "오재민 프로필",
                "출입 카드와 직원 동선을 관리했다. 직원 카드 V-01이 카운터에 걸려 있는 장면이 CCTV에 남아 있다.",
                "오재민 출입 카드 직원 카드 V-01 카운터 CCTV",
                3
            ),
            new InvestigationSeed(
                "인물",
                "이마리 프로필",
                "야간 청소와 폐기물 정리를 맡았다. 차단기 근처에서 청소 카트 바퀴 자국이 확인됐다.",
                "이마리 야간 청소 차단기 청소 카트 바퀴 자국",
                4
            ),
            new InvestigationSeed(
                "인물",
                "최기범 프로필",
                "카페 음료 소모품 납품업자다. 검은 정비 차림으로 1층 로비 CCTV에 기록됐다.",
                "최기범 납품업자 검은 정비 차림 1층 로비 CCTV",
                5
            ),
            new InvestigationSeed(
                "시간",
                "21시 16분 카운터 기록",
                "21시 16분에 피해자가 카운터에서 아이스 아메리카노를 직접 받아 간 기록이 남아 있다.",
                "21시16분 21:16 카운터 피해자 아이스 아메리카노 수령",
                6
            ),
            new InvestigationSeed(
                "물건",
                "피해자의 컵",
                "피해자의 컵 표면 안쪽에서 청포도 멘톨 향에 가까운 성분 반응이 감지됐다.",
                "컵 청포도 멘톨 향 성분 반응 피해자 음료",
                7
            ),
            new InvestigationSeed(
                "장소",
                "C-17 구역 쓰레기통",
                "21시 이후 C-17 구역 쓰레기통은 비어 있었고, 바닥 비닐 아래에서 작은 청색 병이 발견됐다.",
                "C-17 쓰레기통 21시 이후 청색 병 비닐 바닥",
                8
            ),
            new InvestigationSeed(
                "물건",
                "작은 청색 병",
                "병 표면에서 박도현이 쓰던 전자담배 액상과 같은 라벨 조각이 확인됐다.",
                "청색 병 전자담배 액상 라벨 조각 박도현",
                9
            ),
            new InvestigationSeed(
                "기록",
                "공개 라이브 화면",
                "박도현은 사건 추정 시간대에 공개 라이브를 켜 두었다고 진술했다. 정전 전후 화면 밝기와 구도는 흔들리지 않았다.",
                "박도현 공개 라이브 정전 화면 밝기 구도 시간대",
                10
            ),
            new InvestigationSeed(
                "기록",
                "정전 기록",
                "정전은 21시 20분 전후에 발생했다. 정전 전후에도 박도현의 라이브 화면은 같은 구도로 유지됐다.",
                "정전 21시20분 21:20 라이브 화면 구도 박도현",
                11
            ),
            new InvestigationSeed(
                "기록",
                "피해자의 노트북",
                "피해자의 노트북에는 박도현에게 보낸 '오늘 밤 자료를 공개하겠다'는 메시지 초안이 남아 있었다.",
                "피해자 노트북 박도현 오늘 밤 자료 공개 메시지 초안",
                12
            ),
            new InvestigationSeed(
                "기록",
                "자료 공개 계획",
                "피해자는 음료 멘토망 조작 자료를 공개하려고 준비 중이었다.",
                "피해자 자료 공개 음료 멘토망 조작 준비",
                13
            ),
            new InvestigationSeed(
                "물건",
                "붉은 목도리",
                "김서윤의 붉은 목도리 섬유가 상담실 소파에서 발견됐다.",
                "김서윤 붉은 목도리 섬유 상담실 소파",
                14
            ),
            new InvestigationSeed(
                "기록",
                "직원 카드 V-01",
                "직원 카드 V-01은 카운터에 걸려 있었고, 해당 장면이 CCTV에 남아 있다.",
                "직원 카드 V-01 카운터 CCTV 출입 카드",
                15
            ),
            new InvestigationSeed(
                "장소",
                "차단기 근처",
                "차단기 근처에는 이마리의 청소 카트 바퀴와 같은 형태의 자국이 남아 있었다.",
                "차단기 이마리 청소 카트 바퀴 자국",
                16
            ),
            new InvestigationSeed(
                "기록",
                "1층 로비 CCTV",
                "최기범은 검은 정비 차림으로 1층 로비 CCTV에 포착됐다.",
                "최기범 검은 정비 차림 1층 로비 CCTV",
                17
            )
        );

        for (InvestigationSeed item : items) {
            investigationItemRepository.save(new InvestigationItem(
                caseFile,
                item.category(),
                item.title(),
                item.content(),
                item.keywords(),
                item.sortOrder()
            ));
        }
    }

    private SeededAnswerOptions seedAnswerOptions(CaseFile caseFile) {
        AnswerOption culprit = null;
        List<String> culprits = List.of("박도윤", "김서윤", "오재민", "이마리", "최기범");
        for (int index = 0; index < culprits.size(); index++) {
            AnswerOption option = answerOptionRepository.save(new AnswerOption(
                caseFile,
                "culprit",
                culprits.get(index),
                "culprit-" + (index + 1),
                index + 1
            ));
            if (culprits.get(index).equals("박도윤")) {
                culprit = option;
            }
        }

        AnswerOption method = seedOptionsAndFindCorrect(caseFile, "method", List.of(
            "청포도 멘솔향 전자담배 액상을 아메리카노에 섞어 피해자가 마시게 했다.",
            "수면제를 먹인 뒤 상담실에서 목을 졸랐다.",
            "정전 시간을 이용해 둔기로 피해자를 가격했다.",
            "청소용 세제를 커피에 섞어 피해자가 마시게 했다.",
            "배달한 음료 박스 안에 독이 든 음료를 몰래 넣어두었다."
        ), 0);

        AnswerOption motive = seedOptionsAndFindCorrect(caseFile, "motive", List.of(
            "허위 합격 후기와 유료 멘토링 조작 자료가 공개되면 명성과 수익이 무너질 것을 막기 위해",
            "투자금 정산 소송에서 불리한 자료를 없애기 위해",
            "직원카드 무단 사용과 현금 유용 사실을 숨기기 위해",
            "청소대금 미지급에 대한 앙갚음을 하기 위해",
            "납품 미수금 문제로 피해자에게 복수하기 위해"
        ), 0);

        AnswerOption evidence = seedOptionsAndFindCorrect(caseFile, "evidence", List.of(
            "21시 이후 비워진 C-17 쓰레기통에서 나온 청포도 멘솔 액상병과, 정전에도 흔들리지 않은 박도윤의 공부 라이브",
            "상담실 소파에서 발견된 김서윤의 붉은 목도리 섬유",
            "직원카드 V-01이 카운터에 걸려 있었다는 CCTV 장면",
            "차단기 근처에 남은 이마리의 청소 카트 바퀴 자국",
            "최기범이 입고 있던 검은 우비와 1층 로비 CCTV"
        ), 0);

        return new SeededAnswerOptions(culprit, method, motive, evidence);
    }

    private AnswerOption seedOptionsAndFindCorrect(
        CaseFile caseFile,
        String category,
        List<String> labels,
        int correctIndex
    ) {
        AnswerOption correct = null;

        for (int index = 0; index < labels.size(); index++) {
            AnswerOption option = answerOptionRepository.save(new AnswerOption(
                caseFile,
                category,
                labels.get(index),
                category + "-" + (index + 1),
                index + 1
            ));

            if (index == correctIndex) {
                correct = option;
            }
        }

        return correct;
    }

    private record SuspectSeed(
        String name,
        String role,
        String description,
        String firstStatement,
        String suspiciousPoint
    ) {
    }

    private record InvestigationSeed(
        String category,
        String title,
        String content,
        String keywords,
        int sortOrder
    ) {
    }

    private record InvestigationItemSeed(
        String category,
        String target,
        String title,
        String answer,
        String keywords,
        String importance,
        int spoilerLevel,
        String judgementRisk,
        int sortOrder,
        List<String> examples
    ) {
    }

    private record SeededAnswerOptions(
        AnswerOption culprit,
        AnswerOption method,
        AnswerOption motive,
        AnswerOption evidence
    ) {
    }
}
