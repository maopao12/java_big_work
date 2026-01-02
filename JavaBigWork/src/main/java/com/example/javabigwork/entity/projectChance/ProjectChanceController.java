package com.example.javabigwork.entity.projectChance;

import com.example.javabigwork.PageTable;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.salesArea.SalesAreaRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@CrossOrigin
public class ProjectChanceController extends PageTable {
    @Autowired
    private ProjectChanceRepository projectChanceRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private SalesAreaRepository salesAreaRepository;
    // 引入报名表 Repository
    @Autowired
    private ProjectChanceSignupRepository signupRepository;

    // --- 【新增部分】为了支持投标管理页面的下拉框 ---
    // 注意：因为你的类没有加 @RequestMapping("/projectChance")，所以这里要写全路径
    @PostMapping("/projectChance/getAll")
    public List<ProjectChance> getAll() {
        return projectChanceRepository.findAll();
    }
    // --- 【新增结束】 ---

    // 分页查询：type 参数决定查询逻辑
    @PostMapping("/findPageProjectChanceByKey")
    public Page findPageProjectChanceByKey(String pi, String ps, String nameKey,
                                           @RequestParam(defaultValue = "all") String type, // all=所有, my=我的, pending=待分配
                                           HttpServletRequest request) {
        Pageable pageable = getPageable(pi, ps);
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("lastUpdateTime").descending());

        Staff currentStaff = (Staff) request.getSession().getAttribute("staff");

        if ("my".equals(type) && currentStaff != null) {
            // 员工端：查自己负责的
            return projectChanceRepository.findProjectChancePage(nameKey, null, null, null, null, currentStaff.getName(), pageable);
        } else if ("pending".equals(type)) {
            // 管理员/员工端：查所有“待分配”的项目
            return projectChanceRepository.findProjectChancePage(nameKey, null, null, null, "待分配", null, pageable);
        } else {
            // 管理员端：查所有
            return projectChanceRepository.findProjectChancePage(nameKey, null, null, null, null, null, pageable);
        }
    }

    // 保存接口：处理负责人为空的情况
    @PostMapping("/saveProjectChance")
    public String saveProjectChance(@RequestBody ProjectChance saveForm) {
        try {
            saveForm.setLastUpdateTime(new Date());

            // 1. 补全关联对象
            if (saveForm.getClient() != null)
                saveForm.setClient(clientRepository.findByName(saveForm.getClient().getName()));
            if (saveForm.getArea() != null)
                saveForm.setArea(salesAreaRepository.findById(saveForm.getArea().getId()).orElse(null));

            // 2. 核心逻辑：判断是否选择了负责人
            if (saveForm.getPrincipal() != null && saveForm.getPrincipal().getId() != 0) {
                // 如果选了人 -> 状态设为 "已分配/跟踪"
                saveForm.setPrincipal(staffRepository.findById(saveForm.getPrincipal().getId()));
                // 如果是新增，或者之前是待分配，现在有人了，就改为已分配
                if(saveForm.getId() == 0 || "待分配".equals(saveForm.getState())) {
                    saveForm.setState("已分配/跟踪");
                }
            } else {
                // 如果没选人 (ID为0或null) -> 状态设为 "待分配"
                saveForm.setPrincipal(null);
                saveForm.setState("待分配");
            }

            // 新增时设置创建时间
            if (saveForm.getId() == 0) {
                saveForm.setCreateTime(new Date());
                projectChanceRepository.save(saveForm);
                return "新增成功";
            } else {
                projectChanceRepository.save(saveForm);
                return "修改成功";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return e.toString();
        }
    }

    // 删除接口
    @PostMapping("/deleteProjectChance")
    public String deleteProjectChance(int id) {
        try {
            projectChanceRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return e.toString();
        }
    }

    // 关闭接口
    @PostMapping("/closeProjectChance")
    public String closeProjectChance(String closeString, int closeId) {
        try {
            projectChanceRepository.updateContentById(closeString, closeId);
            return "ok";
        } catch (Exception e) {
            return e.toString();
        }
    }

    // 员工报名接口
    @PostMapping("/signupProject")
    public String signupProject(@RequestBody Integer projectId, HttpServletRequest request) {
        Staff staff = (Staff) request.getSession().getAttribute("staff");
        if (staff == null) return "请先登录";

        ProjectChanceSignup exist = signupRepository.findByProjectIdAndStaffId(projectId, staff.getId());
        if (exist != null) return "您已报名该项目，请勿重复报名";

        ProjectChanceSignup signup = new ProjectChanceSignup();
        signup.setProjectId(projectId);
        signup.setStaff(staff);
        signup.setSignupTime(new Date());
        signupRepository.save(signup);
        return "ok";
    }

    // 获取某项目的报名列表
    @GetMapping("/getProjectSignups")
    public List<ProjectChanceSignup> getProjectSignups(@RequestParam Integer projectId) {
        return signupRepository.findByProjectId(projectId);
    }

    // 管理员分配项目
    @PostMapping("/assignProject")
    @Transactional
    public String assignProject(@RequestParam Integer projectId, @RequestParam Integer staffId) {
        ProjectChance p = projectChanceRepository.findById((int)projectId);
        Staff s = staffRepository.findById((int)staffId);
        if (p == null || s == null) return "项目或人员不存在";

        // 1. 设置负责人，更新状态
        p.setPrincipal(s);
        p.setState("已分配/跟踪");
        p.setLastUpdateTime(new Date());
        projectChanceRepository.save(p);

        // 2. 分配成功后，删除该项目的报名记录
        signupRepository.deleteByProjectId(projectId);

        return "ok";
    }

    // 员工完成项目
    @PostMapping("/completeProject")
    public String completeProject(@RequestBody Integer id) {
        ProjectChance p = projectChanceRepository.findById((int)id);
        if (p != null) {
            p.setState("已完成");
            p.setLastUpdateTime(new Date());
            projectChanceRepository.save(p);
            return "ok";
        }
        return "项目不存在";
    }

    @GetMapping("/getMySignupIds")
    public List<Integer> getMySignupIds(HttpServletRequest request) {
        Staff staff = (Staff) request.getSession().getAttribute("staff");
        if (staff == null) return null;

        List<ProjectChanceSignup> list = signupRepository.findByStaffId(staff.getId());
        return list.stream().map(ProjectChanceSignup::getProjectId).toList();
    }
}