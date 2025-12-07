// File: src/main/java/com/ai/chatbot/service/ChatService.java
package com.ai.chatbot.service;

import com.ai.chatbot.entity.*;
import com.ai.chatbot.repository.ChatRepository;
import com.ai.chatbot.repository.ScheduleRepository;
import com.ai.chatbot.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final SubjectRepository subjectRepository;
    private final ScheduleRepository scheduleRepository;
    private final ChatRepository chatRepository;

    public String processQuery(String query, Student student) {
        log.info("Processing query: {} for student: {}", query, student.getStudentCode());

        // Normalize query
        String normalizedQuery = query.toLowerCase()
                .replaceAll("[^a-z0-9àáâãèéêìíòóôõùúýỳỹỷỵựửữừứưụủũụợởỡờớơộổỗồốọỏịỉĩệểễềếẹẻẽăắằặẳẵâấầậẩẫđ\\s]", "")
                .trim();

        // Save user message
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setStudent(student);
        chatMessage.setUserMessage(query);

        String response;

        // Process different types of queries
        if (containsAny(normalizedQuery, "kỳ sau", "học kỳ tiếp theo", "kỳ tới", "semester next")) {
            response = getNextSemesterRecommendation(student);
        } else if (containsAny(normalizedQuery, "môn bắt buộc", "bắt buộc còn", "thiếu môn bắt buộc")) {
            response = getMissingRequiredSubjects(student);
        } else if (containsAny(normalizedQuery, "môn tự chọn", "tự chọn còn", "thiếu môn tự chọn")) {
            response = getRemainingElectiveSubjects(student);
        } else if (containsAny(normalizedQuery, "tổng số tín chỉ", "bao nhiêu tín chỉ", "tín chỉ đã học")) {
            response = getTotalCredits(student);
        } else if (containsAny(normalizedQuery, "môn tiên quyết", "phải học trước", "điều kiện tiên quyết")) {
            response = getPrerequisiteInfo(student);
        } else if (containsAny(normalizedQuery, "tất cả môn học", "danh sách môn", "các môn đã học")) {
            response = getAllSubjects(student);
        } else if (containsAny(normalizedQuery, "lịch học", "thời khóa biểu", "schedule")) {
            response = getScheduleInfo(student);
        } else if (containsAny(normalizedQuery, "xin chào", "hello", "hi", "chào")) {
            response = getWelcomeMessage(student);
        } else if (containsAny(normalizedQuery, "cảm ơn", "thanks", "thank you")) {
            response = "Không có gì! Tôi rất vui được giúp đỡ bạn. Nếu bạn có thêm câu hỏi nào về lộ trình học tập, đừng ngần ngại hỏi tôi nhé! 😊";
        } else {
            response = getGeneralResponse();
        }

        // Save bot response
        chatMessage.setBotResponse(response);
        chatRepository.save(chatMessage);

        return response;
    }

    private String getNextSemesterRecommendation(Student student) {
        List<Subject> studentSubjects = subjectRepository.findByStudentId(student.getId());
        int nextSemester = getNextSemester(student);

        List<SemesterSchedule> nextSemesterSchedules = scheduleRepository.findBySemester(nextSemester);

        if (nextSemesterSchedules.isEmpty()) {
            return "Hiện tại chưa có thông tin lịch học cho kỳ " + nextSemester + ". Vui lòng liên hệ phòng đào tạo để biết thêm chi tiết.";
        }

        // Filter subjects that student hasn't taken yet
        List<String> recommendedSubjects = nextSemesterSchedules.stream()
                .filter(schedule -> {
                    boolean hasTaken = studentSubjects.stream()
                            .anyMatch(subject -> subject.getSubjectCode().equals(schedule.getSubjectCode())
                                    && subject.getStatus() == Subject.SubjectStatus.ĐÃ_HỌC);
                    return !hasTaken;
                })
                .map(SemesterSchedule::getSubjectName)
                .collect(Collectors.toList());

        if (recommendedSubjects.isEmpty()) {
            return "Chúc mừng! Bạn đã hoàn thành tất cả các môn có thể học trong kỳ " + nextSemester + ".\n\n" +
                    "Bạn có thể:\n" +
                    "1. Học các môn tự chọn còn lại\n" +
                    "2. Đăng ký học vượt (nếu đủ điều kiện)\n" +
                    "3. Tham gia các hoạt động ngoại khóa";
        }

        StringBuilder response = new StringBuilder();
        response.append("📚 **Các môn bạn có thể học trong kỳ ").append(nextSemester).append(":**\n\n");

        for (int i = 0; i < recommendedSubjects.size(); i++) {
            response.append(i + 1).append(". ").append(recommendedSubjects.get(i)).append("\n");
        }

        response.append("\n📊 **Thống kê:**\n");
        response.append("- Tổng số môn: ").append(recommendedSubjects.size()).append("\n");
        response.append("- Kỳ học: ").append(nextSemester).append("\n");
        response.append("- Thời gian đăng ký: Thường bắt đầu từ tuần thứ 13 của kỳ hiện tại\n\n");
        response.append("💡 **Lời khuyên:**\n");
        response.append("• Nên đăng ký 4-5 môn/kỳ để đảm bảo chất lượng học tập\n");
        response.append("• Kiểm tra môn tiên quyết trước khi đăng ký\n");
        response.append("• Sắp xếp lịch học hợp lý để tránh trùng giờ");

        return response.toString();
    }

    private String getMissingRequiredSubjects(Student student) {
        List<Subject> missingSubjects = subjectRepository.findByStudentIdAndSubjectTypeAndStatus(
                student.getId(), Subject.SubjectType.BẮT_BUỘC, Subject.SubjectStatus.CHƯA_HỌC);

        if (missingSubjects.isEmpty()) {
            return "🎉 **Chúc mừng!** Bạn đã hoàn thành tất cả các môn bắt buộc trong chương trình đào tạo.\n\n" +
                    "Bây giờ bạn có thể tập trung vào:\n" +
                    "1. Các môn tự chọn\n" +
                    "2. Đồ án tốt nghiệp\n" +
                    "3. Thực tập doanh nghiệp";
        }

        StringBuilder response = new StringBuilder();
        response.append("📋 **Các môn bắt buộc còn thiếu:**\n\n");

        // Group by semester
        Map<Integer, List<Subject>> subjectsBySemester = missingSubjects.stream()
                .collect(Collectors.groupingBy(Subject::getSemester, TreeMap::new, Collectors.toList()));

        int totalCredits = 0;

        for (Map.Entry<Integer, List<Subject>> entry : subjectsBySemester.entrySet()) {
            response.append("**Kỳ ").append(entry.getKey()).append(":**\n");

            for (Subject subject : entry.getValue()) {
                response.append("• ").append(subject.getSubjectName())
                        .append(" (").append(subject.getCredits()).append(" tín chỉ)");

                if (subject.getPrerequisite() != null && !subject.getPrerequisite().isEmpty()) {
                    response.append(" - Cần học trước: ").append(subject.getPrerequisite());
                }
                response.append("\n");

                totalCredits += subject.getCredits();
            }
            response.append("\n");
        }

        response.append("📊 **Tổng kết:**\n");
        response.append("- Số môn còn thiếu: ").append(missingSubjects.size()).append("\n");
        response.append("- Tổng số tín chỉ: ").append(totalCredits).append("\n");
        response.append("- Số kỳ ảnh hưởng: ").append(subjectsBySemester.size()).append("\n\n");

        response.append("⚠️ **Lưu ý quan trọng:**\n");
        response.append("• Các môn bắt buộc phải hoàn thành trước khi tốt nghiệp\n");
        response.append("• Kiểm tra môn tiên quyết để sắp xếp lộ trình hợp lý\n");
        response.append("• Đăng ký học lại nếu đã thi trượt");

        return response.toString();
    }

    private String getRemainingElectiveSubjects(Student student) {
        List<Subject> electiveSubjects = subjectRepository.findByStudentIdAndSubjectType(
                student.getId(), Subject.SubjectType.TỰ_CHỌN);

        List<Subject> remaining = electiveSubjects.stream()
                .filter(subject -> subject.getStatus() == Subject.SubjectStatus.CHƯA_HỌC)
                .collect(Collectors.toList());

        if (remaining.isEmpty()) {
            return "Bạn đã hoàn thành tất cả các môn tự chọn trong chương trình. Đây là một thành tích đáng khen ngợi! 🎓";
        }

        StringBuilder response = new StringBuilder();
        response.append("🎯 **Các môn tự chọn còn lại:**\n\n");

        // Group by credits or category if available
        Map<Integer, List<Subject>> subjectsByCredits = remaining.stream()
                .collect(Collectors.groupingBy(Subject::getCredits));

        for (Map.Entry<Integer, List<Subject>> entry : subjectsByCredits.entrySet()) {
            response.append("**").append(entry.getKey()).append(" tín chỉ:**\n");

            for (Subject subject : entry.getValue()) {
                response.append("• ").append(subject.getSubjectName());

                if (subject.getPrerequisite() != null && !subject.getPrerequisite().isEmpty()) {
                    response.append(" (Cần học trước: ").append(subject.getPrerequisite()).append(")");
                }
                response.append("\n");
            }
            response.append("\n");
        }

        int totalCredits = remaining.stream()
                .mapToInt(Subject::getCredits)
                .sum();

        response.append("📊 **Thông tin tổng hợp:**\n");
        response.append("- Tổng số môn tự chọn còn lại: ").append(remaining.size()).append("\n");
        response.append("- Tổng số tín chỉ cần học: ").append(totalCredits).append("\n\n");

        response.append("💡 **Gợi ý lựa chọn:**\n");
        response.append("1. Chọn môn phù hợp với định hướng nghề nghiệp\n");
        response.append("2. Xem xét môn có nhiều ứng dụng thực tế\n");
        response.append("3. Tham khảo ý kiến từ giảng viên hướng dẫn\n");
        response.append("4. Cân nhắc môn có lịch học phù hợp");

        return response.toString();
    }

    private String getTotalCredits(Student student) {
        List<Subject> completedSubjects = subjectRepository.findByStudentIdAndStatus(
                student.getId(), Subject.SubjectStatus.ĐÃ_HỌC);

        List<Subject> allSubjects = subjectRepository.findByStudentId(student.getId());

        int completedCredits = completedSubjects.stream()
                .mapToInt(Subject::getCredits)
                .sum();

        int totalCredits = allSubjects.stream()
                .mapToInt(Subject::getCredits)
                .sum();

        double progress = totalCredits > 0 ? (completedCredits * 100.0 / totalCredits) : 0;

        StringBuilder response = new StringBuilder();
        response.append("📈 **Thống kê học tập:**\n\n");
        response.append("✅ **Đã hoàn thành:**\n");
        response.append("- Số môn: ").append(completedSubjects.size()).append("\n");
        response.append("- Tổng tín chỉ: ").append(completedCredits).append("\n\n");

        response.append("📚 **Toàn bộ chương trình:**\n");
        response.append("- Tổng số môn: ").append(allSubjects.size()).append("\n");
        response.append("- Tổng tín chỉ: ").append(totalCredits).append("\n\n");

        response.append("📊 **Tiến độ học tập:**\n");
        response.append("- Đã hoàn thành: ").append(String.format("%.1f", progress)).append("%\n");
        response.append("- Còn lại: ").append(totalCredits - completedCredits).append(" tín chỉ\n\n");

        // Progress bar
        int bars = (int) (progress / 5);
        response.append("[");
        for (int i = 0; i < 20; i++) {
            response.append(i < bars ? "█" : "░");
        }
        response.append("] ").append(String.format("%.1f", progress)).append("%\n\n");

        if (progress >= 100) {
            response.append("🎓 **Chúc mừng!** Bạn đã hoàn thành toàn bộ chương trình học!");
        } else if (progress >= 75) {
            response.append("👍 **Rất tốt!** Bạn sắp hoàn thành chương trình. Cố gắng lên!");
        } else if (progress >= 50) {
            response.append("📚 **Tiến độ ổn định.** Hãy tiếp tục phấn đấu!");
        } else {
            response.append("💪 **Cần cố gắng thêm.** Hãy lập kế hoạch học tập chi tiết hơn!");
        }

        return response.toString();
    }

    private String getPrerequisiteInfo(Student student) {
        List<Subject> subjects = subjectRepository.findByStudentId(student.getId());

        Map<String, List<String>> prerequisiteMap = new HashMap<>();
        Map<String, String> subjectCodeToName = new HashMap<>();

        subjects.forEach(subject -> {
            subjectCodeToName.put(subject.getSubjectCode(), subject.getSubjectName());
            if (subject.getPrerequisite() != null && !subject.getPrerequisite().isEmpty()) {
                String[] prerequisites = subject.getPrerequisite().split(",");
                for (String prereq : prerequisites) {
                    String trimmedPrereq = prereq.trim();
                    if (!trimmedPrereq.isEmpty()) {
                        prerequisiteMap.computeIfAbsent(subject.getSubjectName(), k -> new ArrayList<>())
                                .add(trimmedPrereq);
                    }
                }
            }
        });

        if (prerequisiteMap.isEmpty()) {
            return "Không có thông tin môn tiên quyết trong dữ liệu của bạn.\n\n" +
                    "Điều này có thể do:\n" +
                    "1. File Excel không có cột môn tiên quyết\n" +
                    "2. Các môn của bạn không yêu cầu môn học trước\n" +
                    "3. Dữ liệu chưa được nhập đầy đủ";
        }

        StringBuilder response = new StringBuilder();
        response.append("🔗 **Thông tin môn tiên quyết:**\n\n");

        prerequisiteMap.forEach((subjectName, prerequisites) -> {
            response.append("**").append(subjectName).append("** cần học trước:\n");

            for (String prereqCode : prerequisites) {
                String prereqName = subjectCodeToName.getOrDefault(prereqCode, prereqCode);
                response.append("• ").append(prereqName);

                // Check if prerequisite is completed
                boolean isCompleted = subjects.stream()
                        .anyMatch(s -> s.getSubjectCode().equals(prereqCode)
                                && s.getStatus() == Subject.SubjectStatus.ĐÃ_HỌC);

                if (isCompleted) {
                    response.append(" ✅ (Đã hoàn thành)");
                } else {
                    response.append(" ❌ (Chưa học)");
                }
                response.append("\n");
            }
            response.append("\n");
        });

        // Check for unsatisfied prerequisites
        List<String> unsatisfied = new ArrayList<>();
        prerequisiteMap.forEach((subjectName, prerequisites) -> {
            for (String prereqCode : prerequisites) {
                boolean isCompleted = subjects.stream()
                        .anyMatch(s -> s.getSubjectCode().equals(prereqCode)
                                && s.getStatus() == Subject.SubjectStatus.ĐÃ_HỌC);

                if (!isCompleted && !unsatisfied.contains(subjectName)) {
                    unsatisfied.add(subjectName);
                }
            }
        });

        if (!unsatisfied.isEmpty()) {
            response.append("⚠️ **Cảnh báo:** Các môn sau có môn tiên quyết chưa hoàn thành:\n");
            for (String subject : unsatisfied) {
                response.append("• ").append(subject).append("\n");
            }
            response.append("\n");
        }

        response.append("💡 **Lời khuyên:**\n");
        response.append("• Luôn hoàn thành môn tiên quyết trước khi học môn tiếp theo\n");
        response.append("• Kiểm tra kỹ thông tin môn tiên quyết khi đăng ký học phần\n");
        response.append("• Liên hệ phòng đào tạo nếu có thắc mắc về điều kiện tiên quyết");

        return response.toString();
    }

    private String getAllSubjects(Student student) {
        List<Subject> subjects = subjectRepository.findByStudentId(student.getId());

        if (subjects.isEmpty()) {
            return "Chưa có thông tin môn học. Vui lòng upload file Excel để cập nhật dữ liệu.";
        }

        StringBuilder response = new StringBuilder();
        response.append("📚 **Toàn bộ môn học của bạn:**\n\n");

        // Group by semester
        Map<Integer, List<Subject>> subjectsBySemester = subjects.stream()
                .collect(Collectors.groupingBy(Subject::getSemester, TreeMap::new, Collectors.toList()));

        for (Map.Entry<Integer, List<Subject>> entry : subjectsBySemester.entrySet()) {
            response.append("**Kỳ ").append(entry.getKey()).append(":**\n");

            for (Subject subject : entry.getValue()) {
                response.append("• ").append(subject.getSubjectName())
                        .append(" (").append(subject.getCredits()).append(" tín chỉ)")
                        .append(" - ").append(subject.getSubjectType())
                        .append(" - ").append(subject.getStatus());

                if (subject.getPrerequisite() != null && !subject.getPrerequisite().isEmpty()) {
                    response.append(" - Tiên quyết: ").append(subject.getPrerequisite());
                }
                response.append("\n");
            }
            response.append("\n");
        }

        // Statistics
        long totalSubjects = subjects.size();
        long completedSubjects = subjects.stream()
                .filter(s -> s.getStatus() == Subject.SubjectStatus.ĐÃ_HỌC)
                .count();
        long requiredSubjects = subjects.stream()
                .filter(s -> s.getSubjectType() == Subject.SubjectType.BẮT_BUỘC)
                .count();

        response.append("📊 **Thống kê:**\n");
        response.append("- Tổng số môn: ").append(totalSubjects).append("\n");
        response.append("- Đã hoàn thành: ").append(completedSubjects).append("\n");
        response.append("- Môn bắt buộc: ").append(requiredSubjects).append("\n");
        response.append("- Môn tự chọn: ").append(totalSubjects - requiredSubjects).append("\n");

        return response.toString();
    }

    private String getScheduleInfo(Student student) {
        List<Subject> subjects = subjectRepository.findByStudentId(student.getId());
        int currentSemester = getCurrentSemester(student);

        List<SemesterSchedule> currentSchedules = scheduleRepository.findBySemester(currentSemester);
        List<SemesterSchedule> nextSchedules = scheduleRepository.findBySemester(currentSemester + 1);

        StringBuilder response = new StringBuilder();

        if (!currentSchedules.isEmpty()) {
            response.append("📅 **Lịch học kỳ hiện tại (Kỳ ").append(currentSemester).append("):**\n\n");

            // Group by schedule group
            Map<String, List<SemesterSchedule>> schedulesByGroup = currentSchedules.stream()
                    .collect(Collectors.groupingBy(SemesterSchedule::getScheduleGroup));

            schedulesByGroup.forEach((group, schedules) -> {
                response.append("**Nhóm ").append(group).append(":**\n");
                schedules.forEach(schedule -> {
                    response.append("• ").append(schedule.getSubjectName())
                            .append(" (").append(schedule.getSubjectCode()).append(")")
                            .append(" - Tối đa: ").append(schedule.getMaxStudents()).append(" SV\n");
                });
                response.append("\n");
            });
        }

        if (!nextSchedules.isEmpty()) {
            response.append("📅 **Dự kiến lịch học kỳ sau (Kỳ ").append(currentSemester + 1).append("):**\n\n");

            nextSchedules.forEach(schedule -> {
                response.append("• ").append(schedule.getSubjectName())
                        .append(" (").append(schedule.getSubjectCode()).append(")")
                        .append(" - Nhóm ").append(schedule.getScheduleGroup())
                        .append(" - Năm học: ").append(schedule.getAcademicYear()).append("\n");
            });
            response.append("\n");
        }

        if (currentSchedules.isEmpty() && nextSchedules.isEmpty()) {
            response.append("Chưa có thông tin lịch học. Vui lòng upload file Excel lịch học để cập nhật dữ liệu.");
        } else {
            response.append("💡 **Lưu ý:**\n");
            response.append("• Lịch học có thể thay đổi, vui lòng kiểm tra trên hệ thống đào tạo\n");
            response.append("• Đăng ký học phần sớm để đảm bảo có chỗ\n");
            response.append("• Kiểm tra điều kiện tiên quyết trước khi đăng ký");
        }

        return response.toString();
    }

    private String getWelcomeMessage(Student student) {
        return "👋 **Xin chào " + student.getFullName() + "!**\n\n" +
                "Tôi là **Chatbot Hỗ trợ Lộ trình Học tập CNTT**. Tôi có thể giúp bạn:\n\n" +
                "📚 **Về môn học:**\n" +
                "• Xem các môn có thể học kỳ tới\n" +
                "• Kiểm tra môn bắt buộc còn thiếu\n" +
                "• Xem môn tự chọn còn lại\n" +
                "• Thông tin môn tiên quyết\n\n" +
                "📊 **Thống kê học tập:**\n" +
                "• Tổng số tín chỉ đã học\n" +
                "• Tiến độ hoàn thành chương trình\n" +
                "• Danh sách tất cả môn học\n\n" +
                "📅 **Lịch học:**\n" +
                "• Lịch học kỳ hiện tại\n" +
                "• Dự kiến lịch học kỳ sau\n\n" +
                "💡 **Để bắt đầu:**\n" +
                "1. Upload file Excel chứa thông tin môn học của bạn\n" +
                "2. Upload file Excel chứa lịch học (nếu có)\n" +
                "3. Hỏi tôi bất kỳ câu hỏi nào về lộ trình học tập!\n\n" +
                "Hãy cho tôi biết bạn cần hỗ trợ gì nhé! 😊";
    }

    private String getGeneralResponse() {
        return "Tôi là chatbot hỗ trợ lộ trình học tập CNTT. Tôi có thể giúp bạn với:\n\n" +
                "🔍 **Những câu hỏi phổ biến:**\n" +
                "• \"Kỳ sau tôi nên học những môn gì?\"\n" +
                "• \"Tôi đang thiếu những môn bắt buộc nào?\"\n" +
                "• \"Tổng số tín chỉ tôi đã học là bao nhiêu?\"\n" +
                "• \"Môn tự chọn còn lại của tôi?\"\n" +
                "• \"Thông tin môn tiên quyết?\"\n" +
                "• \"Lịch học kỳ tới thế nào?\"\n" +
                "• \"Danh sách tất cả môn học của tôi\"\n\n" +
                "📁 **Yêu cầu dữ liệu:**\n" +
                "Vui lòng upload file Excel trước để tôi có thể phân tích và đưa ra thông tin chính xác nhất!\n\n" +
                "Hãy hỏi tôi bất kỳ câu hỏi nào về lộ trình học tập của bạn!";
    }

    private int getNextSemester(Student student) {
        List<Subject> subjects = subjectRepository.findByStudentId(student.getId());
        if (subjects.isEmpty()) {
            return student.getCurrentSemester() + 1;
        }

        OptionalInt maxSemester = subjects.stream()
                .mapToInt(Subject::getSemester)
                .max();

        return maxSemester.orElse(student.getCurrentSemester()) + 1;
    }

    private int getCurrentSemester(Student student) {
        List<Subject> subjects = subjectRepository.findByStudentId(student.getId());
        if (subjects.isEmpty()) {
            return student.getCurrentSemester();
        }

        OptionalInt maxSemester = subjects.stream()
                .mapToInt(Subject::getSemester)
                .max();

        return maxSemester.orElse(student.getCurrentSemester());
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}