"""
URL configuration for htestai project.

The `urlpatterns` list routes URLs to views. For more information please see:
    https://docs.djangoproject.com/en/5.2/topics/http/urls/
Examples:
Function views
    1. Add an import:  from my_app import views
    2. Add a URL to urlpatterns:  path('', views.home, name='home')
Class-based views
    1. Add an import:  from other_app.views import Home
    2. Add a URL to urlpatterns:  path('', Home.as_view(), name='home')
Including another URLconf
    1. Import the include() function: from django.urls import include, path
    2. Add a URL to urlpatterns:  path('blog/', include('blog.urls'))
"""
from django.contrib import admin
from django.urls import path, include
from htestai.home import home_view

urlpatterns = [
    path('admin/', admin.site.urls),
    path('htestai/home', home_view),
    path('htestai/apicenter/actuator/prometheus', home_view),
    path('htestai/namedistributor/actuator/prometheus', home_view),
    path('htestai/fintechengine/actuator/prometheus', home_view),
    path('htestai/fintechengine/actuator/exportedmetrics', home_view),
    path('htestai/pribadourobotdialogtool/actuator/prometheus', home_view),
    path('htestai/pribadourobotdialogtool/actuator/exportedmetrics', home_view),
    path('htestai/api/v1/actuator/', include('apps.urls')),
    path('htestai/api/v1/', include('apps.urls')),
]
