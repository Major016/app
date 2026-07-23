###===<${keyword_name}>===<${step_name}>===
h_step_id, h_step_name = "${step_id}", "${step_name}.png"
${step_script}
run_log(h_run_id, "SUCCESS", h_step_id, h_step_name, driver.get_screenshot_as_png())