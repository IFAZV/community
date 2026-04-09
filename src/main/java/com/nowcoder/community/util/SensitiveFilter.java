package com.nowcoder.community.util;

import org.apache.commons.lang3.CharUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Component
public class SensitiveFilter {

    private static final Logger logger = LoggerFactory.getLogger(SensitiveFilter.class);

    //替换符
    private static final String REPLACEMENT = "***";

    //根节点
    private TrieNode rootNode = new TrieNode();

    //初始化词树
    @PostConstruct//初始化注释，在构造器之后调用
    public void init() {
        try(//字节流转字符流转缓存
                InputStream is = this.getClass().getClassLoader().getResourceAsStream("sensitive-words.txt");
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                ){
            String keyword;
            while ((keyword = reader.readLine()) != null) {
                this.addKeyword(keyword);
            }
        } catch (IOException e){
            logger.error("加载敏感词文件失败：" + e.getMessage());
        }
    }

    //将一个敏感词添加到前缀树当中去
    private void addKeyword(String keyword) {
        TrieNode tempNode = rootNode;
        for (int i = 0; i < keyword.length(); i++) {
            char c = keyword.charAt(i);//从keyword里拿出第i个字符
            TrieNode subNode = tempNode.getSubNode(c);//找一下有没有创建过这个字符

            if (subNode == null) {
                //初始化子节点
                subNode = new TrieNode();
                tempNode.addSubNode(c, subNode);

                //指向子节点，进入下一轮循环
                tempNode = subNode;

                //设置结束标识
                if (i == keyword.length() - 1) {
                    tempNode.setKeywordEnd(true);//词尾标记
                }
            }
        }
    }

    /**
     * 过滤敏感词
     *
     * @param text 待过滤的问恶魔
     * @return 过滤后的文本
     */
    public String fliter(String text){
        if(StringUtils.isBlank(text)){
            return null;
        }
        //指针1 词树指针
        TrieNode tempNode = rootNode;
        //指针2 大循环指针，指向循环开头
        int begin = 0;
        //指针3 位置指针
        int position = 0;
        //结果
        StringBuilder sb = new StringBuilder();

        while(position < text.length()){
            char c = text.charAt(position);

            //跳过符号
            if (isSymbol(c)){
                //若指针1属于根节点，将此符号计入结果，让指针2向下走一步
                if(tempNode == rootNode){
                    sb.append(c);
                    begin++;
                }
                //无论符号在开头或中间，指针三都向下走一步
                position++;
                continue;
            }

            //检查下级节点
            tempNode = tempNode.getSubNode(c);
            if(tempNode == null){//找不到当前节点对应的敏感字符并且上一个节点不是尾节点
                //begin开头的字符串不是敏感词
                sb.append(text.charAt(begin));
                //进入下一个字符
                position = ++begin;
                //指针1重新指向根节点
                tempNode = rootNode;
            } else if (tempNode.isKeywordEnd()){
                //发现敏感词，将begin-position的字符串替换掉
                sb.append(REPLACEMENT);
                //进入下一个位置
                begin = ++position;
                //重新指向根节点
                tempNode = rootNode;
            } else {
                position++;
            }
        }

        //将最后一段字符计入结果
        sb.append(text.substring(begin));

        return sb.toString();
    }

    //判断是否为符号
    private boolean isSymbol(Character c){
        // 第二个条件为范围为东亚文字范围
        return !CharUtils.isAsciiAlphanumeric(c) && (c<0x2E80 || c>0x9FFF);
    }

    //前缀树结构
    private class TrieNode {

        //关键词结束标识（词尾）
        private boolean isKeywordEnd = false;

        //子节点（key是下级字符，value是下级节点）
        private Map<Character,TrieNode> subNodes = new HashMap<>();

        public boolean isKeywordEnd() {
            return isKeywordEnd;
        }

        public void setKeywordEnd(boolean keywordEnd) {
            isKeywordEnd = keywordEnd;
        }

        //添加子节点
        public void addSubNode(Character c, TrieNode node) {
            subNodes.put(c, node);
        }

        //获取子节点
        public TrieNode getSubNode(Character c){
            return subNodes.get(c);
        }
    }
}
