package com.shewell.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shewell.dto.PaginatedResult;
import com.shewell.entity.AiChatHistory;
import com.shewell.entity.Notification;
import com.shewell.service.AiChatHistoryService;
import com.shewell.service.NotificationService;
import com.shewell.service.SystemConfigService;
import com.shewell.service.ai.AiService;
import com.shewell.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;
    private final NotificationService notificationService;
    private final SystemConfigService systemConfigService;
    private final AiChatHistoryService chatHistoryService;

    /**
     * AI 健康咨询
     */
    @PostMapping("/consult")
    public Result<AiConsultVO> consult(@RequestBody AiConsultDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String answer = aiService.consult(userId, dto.getQuestion(), dto.getContext());

        // 持久化聊天历史
        AiChatHistory history = new AiChatHistory();
        history.setUserId(userId);
        history.setQuestion(dto.getQuestion());
        history.setAnswer(answer);
        history.setContext(dto.getContext());
        history.setModel(defaultProvider());
        history.setCreateTime(LocalDateTime.now());
        chatHistoryService.save(history);

        AiConsultVO vo = new AiConsultVO();
        vo.setAnswer(answer);
        vo.setModel(defaultProvider());
        vo.setDisclaimer("以上回答仅供参考，不构成医疗建议。如有健康问题，请咨询专业医生。");
        return Result.ok(vo);
    }

    /**
     * 获取 AI 咨询历史
     */
    @GetMapping("/history")
    public Result<PaginatedResult<AiChatHistory>> getHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        var wrapper = chatHistoryService.lambdaQuery()
            .eq(AiChatHistory::getUserId, userId)
            .orderByDesc(AiChatHistory::getCreateTime);
        Page<AiChatHistory> result = chatHistoryService.page(new Page<>(page, size), wrapper);
        return Result.ok(new PaginatedResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    /**
     * 获取每日健康建议（带缓存，24h）
     */
    @GetMapping("/advice")
    public Result<AiAdviceVO> getAdvice(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String advice = aiService.getHealthAdvice(userId);
        AiAdviceVO vo = new AiAdviceVO();
        vo.setAdvice(advice);
        vo.setGeneratedAt(LocalDateTime.now().toString());
        return Result.ok(vo);
    }

    /**
     * AI 试纸识别
     */
    @PostMapping("/recognize-strip")
    public Result<AiService.StripResult> recognizeStrip(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        try {
            String base64 = java.util.Base64.getEncoder().encodeToString(file.getBytes());
            AiService.StripResult result = aiService.recognizeStrip(base64);
            return Result.ok(result);
        } catch (Exception e) {
            return Result.fail("试纸识别失败：" + e.getMessage());
        }
    }

    /**
     * AI 试纸识别（移动端 base64 兼容入口）
     */
    @PostMapping("/analyze-strip")
    public Result<AiService.StripResult> analyzeStrip(@RequestBody AiStripDTO dto) {
        if (dto == null || dto.getImage() == null || dto.getImage().isBlank()) {
            return Result.fail("图片不能为空");
        }
        String image = dto.getImage();
        int commaIndex = image.indexOf(',');
        if (image.startsWith("data:") && commaIndex >= 0) {
            image = image.substring(commaIndex + 1);
        }
        return Result.ok(aiService.recognizeStrip(image));
    }

    /**
     * AI 周期分析报告
     */
    @GetMapping("/cycle-analysis")
    public Result<AiCycleAnalysisVO> getCycleAnalysis(
            @RequestParam(defaultValue = "3") int months,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String analysis = aiService.getCycleAnalysis(userId, months);
        AiCycleAnalysisVO vo = new AiCycleAnalysisVO();
        vo.setAnalysis(analysis);
        vo.setMonths(months);
        return Result.ok(vo);
    }

    /**
     * 获取可用 AI 模型列表
     */
    @GetMapping("/models")
    public Result<List<AiService.AiModel>> getModels() {
        return Result.ok(aiService.getAvailableModels());
    }

    private String defaultProvider() {
        String provider = systemConfigService.getConfig("ai.default_provider");
        return provider != null ? provider : "deepseek";
    }

    // ===== DTO / VO =====

    @Data
    public static class AiConsultDTO {
        private String question;
        private String context;
    }

    @Data
    public static class AiConsultVO {
        private String answer;
        private String model;
        private String disclaimer;
    }

    @Data
    public static class AiAdviceVO {
        private String advice;
        private String generatedAt;
    }

    @Data
    public static class AiCycleAnalysisVO {
        private String analysis;
        private int months;
    }

    @Data
    public static class AiStripDTO {
        private String image;
    }
}
