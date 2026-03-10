<%@ include file="/WEB-INF/jsps/taglibs-struts2.jsp" %>

<p class="subtitle"><s:text name="dashboard.subtitle"/></p>

<!-- Dashboard Info -->
<div style="margin-bottom: 15px; padding: 10px; background-color: #f5f5f5; border-radius: 4px;">
    <small>
        <strong>Generated:</strong> <s:property value="dashboard.reportGeneratedAt"/> &nbsp;
        <strong>By User:</strong> <s:property value="dashboard.generatedByUser"/> &nbsp;
        <strong>View Mode:</strong> <strong><s:property value="viewMode"/></strong>
    </small>
</div>

<!-- View Toggle Buttons -->
<div style="margin-bottom: 20px;">
    <a href="dashboard.rol?viewMode=MINIMALIST" class="btn btn-primary btn-sm">
        <i class="glyphicon glyphicon-list"></i> Minimalist View
    </a>
    
    <a href="dashboard.rol?viewMode=FULL" class="btn btn-default btn-sm active">
        <i class="glyphicon glyphicon-th"></i> Full View
    </a>
</div>

<!-- Dashboard Metrics Grid -->
<div class="row">
    
    <s:if test='viewMode == "MINIMALIST"'>
        <!-- Minimalist View -->
        
        <!-- Total Users -->
        <div class="col-md-6">
            <div class="panel panel-info">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.totalUsers"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 2.5em; font-weight: bold; color: #5bc0de; text-align: center;">
                        <s:property value="dashboard.getMetric('totalUsers')"/>
                    </div>
                    <p style="text-align: center; color: #666; margin-top: 10px; font-size: 0.9em;">
                        <s:text name="dashboard.totalUsers.desc"/>
                    </p>
                </div>
            </div>
        </div>
        
        <!-- Top Category -->
        <div class="col-md-6">
            <div class="panel panel-success">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.topCategory"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 2em; font-weight: bold; color: #5cb85c; text-align: center;">
                        <s:property value="dashboard.getMetric('topCategory')"/>
                    </div>
                    <p style="text-align: center; color: #666; margin-top: 10px; font-size: 0.9em;">
                        <s:text name="dashboard.topCategory.desc"/>
                    </p>
                </div>
            </div>
        </div>
        
    </s:if>
    
    <s:else>
        <!-- Full View -->
        
        <!-- Total Users -->
        <div class="col-md-3">
            <div class="panel panel-info">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.totalUsers"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 2em; font-weight: bold; color: #5bc0de; text-align: center;">
                        <s:property value="dashboard.getMetric('totalUsers')"/>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Total Weblogs -->
        <div class="col-md-3">
            <div class="panel panel-info">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.totalWeblogs"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 2em; font-weight: bold; color: #5bc0de; text-align: center;">
                        <s:property value="dashboard.getMetric('totalWeblogs')"/>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Total Posts -->
        <div class="col-md-3">
            <div class="panel panel-warning">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.totalPosts"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 2em; font-weight: bold; color: #f0ad4e; text-align: center;">
                        <s:property value="dashboard.getMetric('totalPosts')"/>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Total Comments -->
        <div class="col-md-3">
            <div class="panel panel-success">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.totalComments"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 2em; font-weight: bold; color: #5cb85c; text-align: center;">
                        <s:property value="dashboard.getMetric('totalComments')"/>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Top Category -->
        <div class="col-md-4">
            <div class="panel panel-success">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.topCategory"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 1.8em; font-weight: bold; color: #5cb85c; text-align: center;">
                        <s:property value="dashboard.getMetric('topCategory')"/>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Top Blog -->
        <div class="col-md-4">
            <div class="panel panel-primary">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.topBlog"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 1.8em; font-weight: bold; color: #5bc0de; text-align: center;">
                        <s:property value="dashboard.getMetric('topBlog')"/>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Average Posts Per User -->
        <div class="col-md-4">
            <div class="panel panel-danger">
                <div class="panel-heading">
                    <h4 class="panel-title"><s:text name="dashboard.avgPostsPerUser"/></h4>
                </div>
                <div class="panel-body">
                    <div style="font-size: 1.8em; font-weight: bold; color: #d9534f; text-align: center;">
                        <s:property value="dashboard.getMetric('averagePostsPerUser')"/>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Top Active Users Leaderboard -->
        <div class="col-md-12">
            <div class="panel panel-default">
                <div class="panel-heading">
                    <h4 class="panel-title">
                        <i class="glyphicon glyphicon-star"></i>
                        <s:text name="dashboard.topActiveUsers"/>
                    </h4>
                </div>
                <div class="panel-body">
                    <s:set var="activeUsers" value="dashboard.getMetric('topActiveUsers')"/>
                    
                    <s:if test="#activeUsers != null && #activeUsers.size() > 0">
                        <table class="table table-striped table-hover">
                            <thead>
                                <tr>
                                    <th style="width: 10%;">Rank</th>
                                    <th style="width: 30%;">Username</th>
                                    <th style="width: 20%;">Posts</th>
                                    <th style="width: 20%;">Comments</th>
                                    <th style="width: 20%;">Total Activity</th>
                                </tr>
                            </thead>
                            <tbody>
                                <s:iterator var="user" value="#activeUsers" status="status">
                                    <tr>
                                        <td>
                                            <s:if test="#status.index == 0">
                                                <span class="badge" style="background-color: #ffd700; color: #333; font-size: 1.1em;">
                                                    <s:property value="#status.index + 1"/>
                                                </span>
                                            </s:if>
                                            <s:elseif test="#status.index == 1">
                                                <span class="badge" style="background-color: #c0c0c0; color: #333; font-size: 1.1em;">
                                                    <s:property value="#status.index + 1"/>
                                                </span>
                                            </s:elseif>
                                            <s:elseif test="#status.index == 2">
                                                <span class="badge" style="background-color: #cd7f32; color: white; font-size: 1.1em;">
                                                    <s:property value="#status.index + 1"/>
                                                </span>
                                            </s:elseif>
                                            <s:else>
                                                <span class="badge">
                                                    <s:property value="#status.index + 1"/>
                                                </span>
                                            </s:else>
                                        </td>
                                        <td><strong><s:property value="#user.username"/></strong></td>
                                        <td><s:property value="#user.posts"/></td>
                                        <td><s:property value="#user.comments"/></td>
                                        <td>
                                            <span style="color: #d9534f; font-weight: bold;">
                                                <s:property value="#user.totalActivity"/>
                                            </span>
                                        </td>
                                    </tr>
                                </s:iterator>
                            </tbody>
                        </table>
                    </s:if>
                    <s:else>
                        <p class="text-muted"><s:text name="dashboard.noUserActivity"/></p>
                    </s:else>
                </div>
            </div>
        </div>
        
    </s:else>
    
</div>