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
    private final AnswerOptionRepository answerOptionRepository;
    private final CaseSolutionRepository caseSolutionRepository;
    private final PlayerSessionRepository playerSessionRepository;
    private final SubmissionRepository submissionRepository;

    public DataSeeder(
        CaseFileRepository caseFileRepository,
        CaseImageRepository caseImageRepository,
        SuspectRepository suspectRepository,
        ClueRepository clueRepository,
        AnswerOptionRepository answerOptionRepository,
        CaseSolutionRepository caseSolutionRepository,
        PlayerSessionRepository playerSessionRepository,
        SubmissionRepository submissionRepository
    ) {
        this.caseFileRepository = caseFileRepository;
        this.caseImageRepository = caseImageRepository;
        this.suspectRepository = suspectRepository;
        this.clueRepository = clueRepository;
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
        SeededAnswerOptions options = seedAnswerOptions(caseFile);

        caseSolutionRepository.save(new CaseSolution(
            caseFile,
            options.culprit().getId(),
            options.method().getId(),
            options.motive().getId(),
            options.evidence().getId(),
            "박도윤은 허위 합격 후기와 유료 멘토링 조작 자료가 공개될 위기에 놓이자 청포도 멘솔향 전자담배 액상을 아메리카노에 섞었다. 21시 이후 비워진 C-17 쓰레기통에서 나온 액상병과 정전에도 흔들리지 않은 공부 라이브가 결정적 증거다."
        ));
    }

    private void deleteExistingCase001() {
        if (caseFileRepository.findBySlug(CASE_001_SLUG).isEmpty()) {
            return;
        }

        submissionRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        playerSessionRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        caseSolutionRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        caseImageRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        suspectRepository.deleteByCaseFileSlug(CASE_001_SLUG);
        clueRepository.deleteByCaseFileSlug(CASE_001_SLUG);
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

    private record SeededAnswerOptions(
        AnswerOption culprit,
        AnswerOption method,
        AnswerOption motive,
        AnswerOption evidence
    ) {
    }
}
