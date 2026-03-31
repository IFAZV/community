package com.nowcoder.community.controller;

import com.nowcoder.community.annotation.LoginRequired;
import com.nowcoder.community.entity.User;
import com.nowcoder.community.service.UserService;
import com.nowcoder.community.util.CommunityUtil;
import com.nowcoder.community.util.HostHolder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

@Controller
@RequestMapping("/user")
public class UserController {

    private static Logger logger = LoggerFactory.getLogger(UserController.class);

    @Value("${community.path.upload}")
    private String uploadPath;

    @Value("${community.path.domain}")
    private String domain;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Autowired
    private UserService userService;

    @Autowired
    private HostHolder hostHolder;

    @LoginRequired
    @RequestMapping(path = "/setting", method = RequestMethod.GET)
    public String getSettingPage(Model model) {
        return "/site/setting";
    }

    @LoginRequired
    //上传头像
    @RequestMapping(path = "/upload", method = RequestMethod.POST)
    public String uploadHeader(MultipartFile headerImage, Model model) {//上传的头像传入MultipartFile，MultipartFile类似文件的指针
        if (headerImage == null) {//为空
            model.addAttribute("message", "您没有选择文件！");
            return "/site/setting";//没图片，继续呆在setting页面
        }

        String fileName = headerImage.getOriginalFilename();//得到原始文件名，目的是得到后缀
        String suffix = fileName.substring(fileName.lastIndexOf("."));//截取最后一个点的后面的所有字符串，即后缀
        if (StringUtils.isBlank(suffix)) {//如果没后缀
            model.addAttribute("message", "文件格式不正确");
            return "/site/setting";
        }
        //生成随机文件名
        fileName = CommunityUtil.generateUuid() + suffix;
        //确定文件存放路径
        File dest = new File(uploadPath + "/" + fileName);
        try {
            headerImage.transferTo(dest);
        } catch (IOException e) {
            logger.error("上传文件失败：" + e.getMessage());
            throw new RuntimeException("上传文件失败，服务器发生异常" + e);
        }

        // 更新当前用户头像的路径（web路径）
        //http://localhost:8080/community/user/header/xxx.png
        User user = hostHolder.getUser();
        String headerUrl = domain + contextPath + "/user/header/" + fileName;//允许外界访问的web路径
        userService.updateHeader(user.getId(), headerUrl);//更新头像

        return "redirect:/index";
    }

    @RequestMapping(path = "/header/{fileName}",method = RequestMethod.GET)//fileName为GET参数
    public void getHeader(@PathVariable("fileName") String fileName, HttpServletResponse response) {
        //服务器存放路径
        fileName = uploadPath + "/" + fileName;
        //文件后缀
        String suffix = fileName.substring(fileName.lastIndexOf("."));
        //响应图片
        response.setContentType("image/" + suffix);//设定响应类型，"image/"为http预定义图片类型
        try (//括号里的用完会自己关
                OutputStream os = response.getOutputStream();//输出图片流工具，OutputString类似接口
                FileInputStream fis = new FileInputStream(fileName);//读取服务器文件工具
        ) {
            byte[] buffer = new byte[1024];//缓存，一次传输1024字节的数据
            int b = 0;
            while ((b = fis.read(buffer)) != -1) {//重复传输1024字节数据流
                os.write(buffer, 0, b);//像前端写入图片数据，从0开始，写道读取到的长度
            }

        } catch (IOException e) {
            logger.error("读取图像失败" + e.getMessage());
        }
    }


}