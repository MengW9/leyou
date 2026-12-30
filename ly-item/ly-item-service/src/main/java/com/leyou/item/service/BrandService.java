package com.leyou.item.service;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.leyou.common.pojo.PageResult;
import com.leyou.item.mapper.BrandMapper;
import com.leyou.item.pojo.Brand;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Wang
 * @create 2018/11/9 11:44
 */
@Service
public class BrandService {

    private static final Set<String> ALLOWED_SORT_COLUMNS =
            new HashSet<>(Arrays.asList("id", "name", "letter"));

    @Autowired
    private BrandMapper brandMapper;

    public PageResult<Brand> queryBrandPage(
            Integer page, Integer rows, String sortBy, Boolean desc, String key) {
        // 开始分页
        int safePage = (page == null || page < 1) ? 1 : page;
        int safeRows = (rows == null || rows < 1) ? 5 : Math.min(rows, 100);
        PageHelper.startPage(safePage, safeRows);
        // 过滤
        Example example = new Example(Brand.class);
        if (StringUtils.isNotBlank(key)) {
            example.createCriteria().andLike("name", "%" + key + "%")
                    .orEqualTo("letter", key);
        }
        // Why: 对 sortBy 做白名单校验并判空 desc，防止 ORDER BY SQL 注入与自动拆箱 NPE
        if (StringUtils.isNotBlank(sortBy) && ALLOWED_SORT_COLUMNS.contains(sortBy.trim().toLowerCase())) {
            String orderByClause = sortBy.trim().toLowerCase() + (Boolean.TRUE.equals(desc) ? " DESC" : " ASC");
            example.setOrderByClause(orderByClause);
        }
        // 查询
        Page<Brand> pageInfo = (Page<Brand>) brandMapper.selectByExample(example);
        // 返回结果
        return new PageResult<>(pageInfo.getTotal(), pageInfo);
    }

    @Transactional
    public void saveBrand(Brand brand, List<Long> cids) {
        // 新增品牌信息
        this.brandMapper.insert(brand);
        // 新增品牌和分类中间表
        if (cids != null) {
            for (Long cid : cids) {
                this.brandMapper.insertCategoryBrand(cid, brand.getId());
            }
        }
    }

    @Transactional
    public void deleteBrand(Long id) {
        this.brandMapper.deleteCategoryBrand(id);
        this.brandMapper.deleteByPrimaryKey(id);
    }

    @Transactional
    public void updateBrand(Brand brand, List<Long> cids) {
        this.brandMapper.updateByPrimaryKey(brand);
        this.brandMapper.deleteCategoryBrand(brand.getId());
        // 新增品牌和分类中间表
        if (cids != null) {
            for (Long cid : cids) {
                this.brandMapper.insertCategoryBrand(cid, brand.getId());
            }
        }
    }
}
