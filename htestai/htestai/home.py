from django.http import JsonResponse
from django.views.decorators.http import require_GET


@require_GET
def home_view(request):
    return JsonResponse({"message": "ok"}, status=200)


