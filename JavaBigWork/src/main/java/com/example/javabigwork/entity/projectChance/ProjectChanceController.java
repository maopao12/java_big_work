package com.example.javabigwork.entity.projectChance;

import com.example.javabigwork.PageTable;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.salesArea.SalesAreaRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
import com.example.javabigwork.util.SessionUtils; // 引入工具类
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
    @Autowired
    private ProjectChanceSignupRepository signupRepository;

    @PostMapping("/projectChance/getAll")
    public List<ProjectChance> getAll() {
        return projectChanceRepository.findAll();
    }

    @PostMapping("/findPageProjectChanceByKey")
    public Page findPageProjectChanceByKey(String pi, String ps, String nameKey,
                                           @RequestParam(defaultValue = "all") String type,
                                           HttpServletRequest request) {
        Pageable pageable = getPageable(pi, ps);
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("lastUpdateTime").descending());

        // 【修改1】
        Staff currentStaff = SessionUtils.getCurrentStaff(request);
        if(currentStaff == null) return Page.empty();

        if ("my".equals(type)) {
            // 员工端：查自己负责的
            return projectChanceRepository.findProjectChancePage(nameKey, null, null, null, null, currentStaff.getName(), pageable);
        } else if ("pending".equals(type)) {
            // 待分配
            return projectChanceRepository.findProjectChancePage(nameKey, null, null, null, "待分配", null, pageable);
        } else {
            // 管理员端：查所有
            return projectChanceRepository.findProjectChancePage(nameKey, null, null, null, null, null, pageable);
        }
    }

    @PostMapping("/saveProjectChance")
    public String saveProjectChance(@RequestBody ProjectChance saveForm) {
        try {
            saveForm.setLastUpdateTime(new Date());

            if (saveForm.getClient() != null)
                saveForm.setClient(clientRepository.findByName(saveForm.getClient().getName()));
            if (saveForm.getArea() != null)
                saveForm.setArea(salesAreaRepository.findById(saveForm.getArea().getId()).orElse(null));

            if (saveForm.getPrincipal() != null && saveForm.getPrincipal().getId() != 0) {
                saveForm.setPrincipal(staffRepository.findById(saveForm.getPrincipal().getId()));
                if(saveForm.getId() == 0 || "待分配".equals(saveForm.getState())) {
                    saveForm.setState("已分配/跟踪");
                }
            } else {
                saveForm.setPrincipal(null);
                saveForm.setState("待分配");
            }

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

    @PostMapping("/deleteProjectChance")
    public String deleteProjectChance(int id) {
        try {
            projectChanceRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return e.toString();
        }
    }

    @PostMapping("/closeProjectChance")
    public String closeProjectChance(String closeString, int closeId) {
        try {
            projectChanceRepository.updateContentById(closeString, closeId);
            return "ok";
        } catch (Exception e) {
            return e.toString();
        }
    }

    @PostMapping("/signupProject")
    public String signupProject(@RequestBody Integer projectId, HttpServletRequest request) {
        // 【修改2】
        Staff staff = SessionUtils.getCurrentStaff(request);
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

    @GetMapping("/getProjectSignups")
    public List<ProjectChanceSignup> getProjectSignups(@RequestParam Integer projectId) {
        return signupRepository.findByProjectId(projectId);
    }

    @PostMapping("/assignProject")
    @Transactional
    public String assignProject(@RequestParam Integer projectId, @RequestParam Integer staffId) {
        ProjectChance p = projectChanceRepository.findById((int)projectId);
        Staff s = staffRepository.findById((int)staffId);
        if (p == null || s == null) return "项目或人员不存在";

        p.setPrincipal(s);
        p.setState("已分配/跟踪");
        p.setLastUpdateTime(new Date());
        projectChanceRepository.save(p);

        signupRepository.deleteByProjectId(projectId);

        return "ok";
    }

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
        // 【修改3】
        Staff staff = SessionUtils.getCurrentStaff(request);
        if (staff == null) return null;

        List<ProjectChanceSignup> list = signupRepository.findByStaffId(staff.getId());
        return list.stream().map(ProjectChanceSignup::getProjectId).toList();
    }
}