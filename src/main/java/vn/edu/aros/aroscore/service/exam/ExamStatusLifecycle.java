package vn.edu.aros.aroscore.service.exam;

import vn.edu.aros.aroscore.entity.Exam;
import vn.edu.aros.aroscore.entity.OnlineExamSettings;
import vn.edu.aros.aroscore.entity.enums.ExamMode;
import vn.edu.aros.aroscore.entity.enums.ExamStatus;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;
public final class ExamStatusLifecycle {

    private static final Set<ExamStatus> AUTO_MANAGED = EnumSet.of(ExamStatus.UPCOMING, ExamStatus.ONGOING);

    private ExamStatusLifecycle() {
    }

    /** Trạng thái hiệu lực theo lịch (không ghi DB). */
    public static ExamStatus effectiveStatus(Exam exam, LocalDateTime now) {
        if (exam == null || exam.getExamMode() == ExamMode.OMR_PAPER) {
            return ExamStatus.DRAFT;
        }
        OnlineExamSettings settings = exam.getOnlineSettings();
        if (settings == null || settings.getStatus() == null) {
            return ExamStatus.DRAFT;
        }
        return effectiveStatus(settings.getStatus(), settings.getStartAt(), settings.getEndAt(), now);
    }

    public static ExamStatus effectiveStatus(
        ExamStatus stored, LocalDateTime startAt, LocalDateTime endAt, LocalDateTime now) {
        if (stored == null) return ExamStatus.DRAFT;
        if (!AUTO_MANAGED.contains(stored)) return stored;
        LocalDateTime at = now != null ? now : LocalDateTime.now();
        if (endAt != null && at.isAfter(endAt)) return ExamStatus.CLOSED;
        if (stored == ExamStatus.ONGOING) return ExamStatus.ONGOING;   // đã mở thì không quay lại UPCOMING
        if (startAt != null && at.isBefore(startAt)) return ExamStatus.UPCOMING;
        return ExamStatus.ONGOING;                                      // UPCOMING đã đến giờ mở
    }

    /**
     * Ghi lại status nếu lịch đòi hỏi thay đổi. Trả {@code true} khi đã đổi.
     * Chỉ đụng {@code UPCOMING}/{@code ONGOING}.
     */
    public static boolean syncStoredStatus(Exam exam, LocalDateTime now) {
        if (exam == null || exam.getExamMode() == ExamMode.OMR_PAPER) {
            return false;
        }
        OnlineExamSettings settings = exam.getOnlineSettings();
        if (settings == null || settings.getStatus() == null) {
            return false;
        }
        ExamStatus stored = settings.getStatus();
        if (!AUTO_MANAGED.contains(stored)) {
            return false;
        }
        ExamStatus effective = effectiveStatus(stored, settings.getStartAt(), settings.getEndAt(), now);
        if (effective == stored) {
            return false;
        }
        settings.setStatus(effective);
        return true;
    }

    /** Kiểm tra GV có được chuyển status thủ công không. */
    public static void assertManualTransition(ExamStatus from, ExamStatus to) {
        if (to == null || from == to) {
            return;
        }
        if (from == null) {
            from = ExamStatus.DRAFT;
        }
        if (!allowedManualTargets(from).contains(to)) {
            throw new IllegalArgumentException(
                    "Không thể chuyển trạng thái đề từ " + from + " sang " + to);
        }
    }

    public static boolean isTerminal(ExamStatus status) {
        return status == ExamStatus.CLOSED;
    }

    public static boolean isOpenForTaking(ExamStatus status) {
        return status == ExamStatus.UPCOMING || status == ExamStatus.ONGOING;
    }

    private static Set<ExamStatus> allowedManualTargets(ExamStatus from) {
    return switch (from) {
        case DRAFT    -> EnumSet.of(ExamStatus.UPCOMING, ExamStatus.ONGOING);
        case UPCOMING -> EnumSet.of(ExamStatus.CLOSED);
        case ONGOING  -> EnumSet.of(ExamStatus.CLOSED);
        case CLOSED   -> EnumSet.noneOf(ExamStatus.class);
    };
    }
}
