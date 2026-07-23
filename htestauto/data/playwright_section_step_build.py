###===<${keyword_name}>===<${step_name}>===
h_run_id, h_step_id, h_step_name = "${run_id}", "${step_id}", "${step_name}.png"
${step_script}
run_log(h_run_id, "SUCCESS", h_step_id, h_step_name, page.screenshot(timeout=6000))