package com.senzhi.module.sm.service.impl;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.module.ex.service.ExQuestionDraft;
import com.senzhi.module.ex.service.ExQuestionService;
import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.service.IdentifyTaskService;
import com.senzhi.module.idt.vo.IdentifyCandidateVO;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.obs.pojo.ObsObservation;
import com.senzhi.module.obs.service.ObservationService;
import com.senzhi.module.obs.util.ObsConstants;
import com.senzhi.module.sm.service.AudioService;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 校验与播放音频、调用其他模块的音频相关服务。模块：sm，作者：M4，日期：2026-12-08。 */
@Service
public class AudioServiceImpl implements AudioService {
    private final FileService files;
    private final IdentifyTaskService tasks;
    private final ObservationService observations;
    private final ExQuestionService questions;

    public AudioServiceImpl(FileService files, IdentifyTaskService tasks, ObservationService observations,
                            ExQuestionService questions) {
        this.files = files;
        this.tasks = tasks;
        this.observations = observations;
        this.questions = questions;
    }

    /** 校验类型与内容后，通过公共文件服务登记音频。 */
    public FileInfo upload(MultipartFile file, LoginUser user) {
        validateFile(file, 20);
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        String mime = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        try (InputStream input = new BufferedInputStream(file.getInputStream())) {
            if (name.endsWith(".wav") && mime.matches("audio/(wav|wave|x-wav|vnd.wave)|application/octet-stream|")) {
                if (!AudioFileFormat.Type.WAVE.equals(AudioSystem.getAudioFileFormat(input).getType())) {
                    throw invalidAudio();
                }
            } else if (name.endsWith(".mp3") && mime.matches("audio/(mpeg|mp3|x-mp3)|application/octet-stream|")) {
                if (!hasMp3Frame(input, file.getSize())) {
                    throw invalidAudio();
                }
            } else {
                throw invalidAudio();
            }
        } catch (IOException | UnsupportedAudioFileException e) {
            throw invalidAudio();
        }
        return files.upload(file, user.getId());
    }

    /** 图片样本也通过公共服务保存。 */
    public FileInfo uploadImage(MultipartFile file, LoginUser user) {
        validateFile(file, 5);
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!name.matches(".*\\.(jpg|jpeg|png)")) {
            throw new BusinessException(50001, "图片样本支持 JPG 或 PNG");
        }
        try (InputStream input = new BufferedInputStream(file.getInputStream());
             javax.imageio.stream.ImageInputStream image = ImageIO.createImageInputStream(input)) {
            if (image == null) {
                throw new BusinessException(50001, "图片格式无效");
            }
            java.util.Iterator<javax.imageio.ImageReader> readers = ImageIO.getImageReaders(image);
            if (!readers.hasNext()) {
                throw new BusinessException(50001, "请选择有效的 JPG 或 PNG 图片");
            }
            javax.imageio.ImageReader reader = readers.next();
            try {
                String actual = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!actual.equals(name.endsWith(".png") ? "png" : "jpeg")) {
                    throw new BusinessException(50001, "图片内容与扩展名不一致");
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new BusinessException(50001, "图片无法读取");
        }
        return files.upload(file, user.getId());
    }

    /** 获取供页面展示的音频属性，隐藏服务端文件路径。 */
    public Map<String, Object> information(Long id, LoginUser user) {
        FileInfo file = ownedAudio(id, user);
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("id", id);
        result.put("name", file.getOriginName());
        result.put("format", file.getExt().toUpperCase(Locale.ROOT));
        result.put("sizeBytes", file.getSizeBytes());
        result.put("durationSec", "wav".equalsIgnoreCase(file.getExt()) ? wavSeconds(files.loadPhysicalFile(id)) : null);
        return result;
    }

    /** 仅允许上传者直接通过文件 ID 播放自己的录音。 */
    public FileInfo ownedAudio(Long id, LoginUser user) {
        FileInfo file = files.detail(id);
        if (!user.getId().equals(file.getUploaderId()) || !isAudio(file.getExt())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "音频不存在或不可见");
        }
        return file;
    }

    /** 通过 M3 创建任务，上传文件本身不会增加样本。 */
    public Long submitRecognition(Long fileId, LoginUser user, boolean mobile) {
        ownedAudio(fileId, user);
        String clientType = mobile ? IdtConst.CLIENT_MOBILE : IdtConst.CLIENT_WEB;
        return tasks.submitTask(IdentifyTaskType.AUDIO.name(), fileId, user.getId(), clientType).getId();
    }

    /** 由 M3 返回状态、候选物种、分值、来源与辨识说明。 */
    public Map<String, Object> status(Long taskId, LoginUser user) {
        IdentifyTaskVO task = audioTask(taskId, user);

        List<Map<String, Object>> candidates = new ArrayList<>();
        for (IdentifyCandidateVO candidate : task.getCandidates()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("speciesId", candidate.getSpeciesId());
            item.put("speciesName", candidate.getName());
            item.put("score", candidate.getScore());
            candidates.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("taskId", task.getId());
        result.put("status", task.getStatus());
        result.put("source", task.getSource());
        result.put("candidates", candidates);
        result.put("errorMsg", task.getErrorMsg());
        if (IdtConst.STATUS_SUCCESS.equals(task.getStatus()) && IdtConst.SOURCE_SIMULATED.equals(task.getSource())) {
            result.put("description", "模拟辨识根据音频文件摘要生成候选物种。");
        }
        return result;
    }

    /** 调用 M9 创建声音观察记录。 */
    public Long saveObservation(Long taskId, String habitat, BigDecimal longitude, BigDecimal latitude, String notes, LoginUser user) {
        if (longitude.abs().compareTo(BigDecimal.valueOf(180)) > 0 || latitude.abs().compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "经纬度超出有效范围");
        }
        IdentifyTaskVO task = completedAudioTask(taskId, user);
        ObsObservation observation = new ObsObservation();
        observation.setObserverId(user.getId());
        observation.setOrgId(user.getOrgId());
        observation.setSourceId(task.getId());
        observation.setLongitude(longitude);
        observation.setLatitude(latitude);
        observation.setHabitat(field(habitat, 200, false));
        observation.setRemark(field(notes, 500, false));
        observation.setMediaCount(1);
        Long observationId = observations.createFromAudio(observation).getId();
        files.bind(task.getFileId(), ObsConstants.BIZ_OBSERVATION_MEDIA, observationId, 0, user.getId());
        return observationId;
    }

    /** 调用 M7 创建音频求证问题。 */
    public Long submitExpertQuestion(Long taskId, String title, String content, LoginUser user) {
        IdentifyTaskVO task = completedAudioTask(taskId, user);
        ExQuestionDraft draft = new ExQuestionDraft();
        draft.setSourceType(ObsConstants.SOURCE_AUDIO);
        draft.setSourceId(task.getId());
        draft.setTitle(field(title, 200, true));
        draft.setContent(field(content, 2000, true));
        draft.setFileIds(task.getFileId().toString());
        return questions.saveQuestion(draft, user);
    }

    private IdentifyTaskVO audioTask(Long taskId, LoginUser user) {
        IdentifyTaskVO task = tasks.detail(taskId, user.getId(), false);
        if (!IdtConst.MEDIA_AUDIO.equals(task.getMediaType())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "声音辨识任务不存在");
        }
        return task;
    }

    private IdentifyTaskVO completedAudioTask(Long taskId, LoginUser user) {
        IdentifyTaskVO task = audioTask(taskId, user);
        if (!IdtConst.STATUS_SUCCESS.equals(task.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "声音辨识成功后才能提交");
        }
        ownedAudio(task.getFileId(), user);
        return task;
    }

    /** 通过 M1 读取已经鉴权的文件实体，由 Spring 支持 Range 播放。 */
    public File physical(Long id) {
        return files.loadPhysicalFile(id);
    }

    private static String field(String text, int max, boolean required) {
        String value = text == null ? "" : text.trim();
        if (value.length() > max || required && value.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请按字段长度要求填写内容");
        }
        return value;
    }

    static boolean isAudio(String ext) {
        return "wav".equalsIgnoreCase(ext) || "mp3".equalsIgnoreCase(ext);
    }

    static Integer wavSeconds(File file) {
        try {
            AudioFileFormat format = AudioSystem.getAudioFileFormat(file);
            float rate = format.getFormat().getFrameRate();
            return rate > 0 && format.getFrameLength() >= 0 ? (int) Math.round(format.getFrameLength() / (double) rate) : null;
        } catch (IOException | UnsupportedAudioFileException e) {
            return null;
        }
    }

    private void validateFile(MultipartFile file, int maxMb) {
        if (file == null || file.isEmpty() || file.getSize() > maxMb * 1024L * 1024L) {
            throw new BusinessException(50001, "请选择有效文件，大小上限为 " + maxMb + " MB");
        }
    }

    private BusinessException invalidAudio() {
        return new BusinessException(50001, "上传内容须为有效的 WAV 或 MP3");
    }

    private boolean hasMp3Frame(InputStream input, long size) throws IOException {
        input.mark(12);
        byte[] header = new byte[10];
        if (new java.io.DataInputStream(input).read(header) != header.length) {
            return false;
        }
        long skip = 0;
        if (header[0] == 'I' && header[1] == 'D' && header[2] == '3') {
            for (int i = 6; i < 10; i++) {
                if (header[i] < 0) {
                    return false;
                }
                skip = (skip << 7) | header[i];
            }
            if ((header[5] & 0x10) != 0) {
                skip += 10;
            }
            if (skip > size - 14) {
                return false;
            }
            while (skip > 0) {
                long moved = input.skip(skip);
                if (moved == 0) {
                    return false;
                }
                skip -= moved;
            }
        } else {
            input.reset();
        }
        int sync = input.read();
        int versionAndLayer = input.read();
        int rate = input.read();
        return sync == 0xff && (versionAndLayer & 0xe0) == 0xe0 && (versionAndLayer & 0x18) != 0x08
                && (versionAndLayer & 0x06) == 0x02 && rate >= 0 && (rate & 0xf0) > 0
                && (rate & 0xf0) < 0xf0 && (rate & 0x0c) != 0x0c && input.read() >= 0;
    }
}
