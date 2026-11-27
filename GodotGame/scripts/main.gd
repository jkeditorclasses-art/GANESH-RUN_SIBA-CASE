extends Node3D

const PLAYER_SCRIPT = preload("res://scripts/player.gd")

var player: CharacterBody3D
var camera: Camera3D
var hud: CanvasLayer
var score := 0
var coins := 0
var game_over := false
var world_speed := 16.0
var road_segments: Array[Node3D] = []
var obstacles: Array[Node3D] = []
var coin_nodes: Array[Node3D] = []
var spawn_distance := 0.0
var swipe_start := Vector2.ZERO
var hud_score: Label
var hud_coins: Label
var message: Label

func _ready() -> void:
    _make_environment()
    _make_camera()
    _make_player()
    _make_hud()
    for i in range(7):
        _add_road_segment(-float(i) * 24.0)
    _add_decorations()

func _process(delta: float) -> void:
    if game_over:
        return
    score += int(delta * 10.0)
    spawn_distance += world_speed * delta
    if spawn_distance > 11.0:
        spawn_distance = 0.0
        _spawn_row()
    for segment in road_segments:
        segment.position.z += world_speed * delta
        if segment.position.z > 28.0:
            segment.position.z -= 7.0 * 24.0
    for item in obstacles.duplicate():
        item.position.z += world_speed * delta
        if item.position.z > 7.0:
            obstacles.erase(item)
            item.queue_free()
        elif abs(item.position.z - player.position.z) < 1.0 and abs(item.position.x - player.position.x) < 0.9 and not player.sliding:
            _end_game()
    for item in coin_nodes.duplicate():
        item.position.z += world_speed * delta
        item.rotate_y(delta * 2.5)
        if item.position.z > 7.0:
            coin_nodes.erase(item)
            item.queue_free()
        elif abs(item.position.z - player.position.z) < 1.2 and abs(item.position.x - player.position.x) < 1.0:
            coins += 1
            coin_nodes.erase(item)
            item.queue_free()
    hud_score.text = "SCORE  %d" % score
    hud_coins.text = "🪙  %d" % coins
    camera.position = Vector3(player.position.x * 0.25, 5.2, 8.5)
    camera.look_at(Vector3(player.position.x * 0.2, 0.8, -9.0), Vector3.UP)

func _input(event: InputEvent) -> void:
    if event is InputEventScreenTouch:
        if event.pressed:
            swipe_start = event.position
        else:
            _handle_swipe(event.position - swipe_start)
    elif event is InputEventMouseButton and event.button_index == MOUSE_BUTTON_LEFT:
        if event.pressed:
            swipe_start = event.position
        else:
            _handle_swipe(event.position - swipe_start)
    elif event is InputEventKey and event.pressed and not event.echo:
        if event.keycode == KEY_LEFT: player.change_lane(-1)
        elif event.keycode == KEY_RIGHT: player.change_lane(1)
        elif event.keycode == KEY_UP: player.jump()
        elif event.keycode == KEY_DOWN: player.slide()

func _handle_swipe(delta: Vector2) -> void:
    if game_over:
        _restart()
        return
    if delta.length() < 35.0:
        return
    if abs(delta.x) > abs(delta.y):
        player.change_lane(1 if delta.x > 0 else -1)
    elif delta.y < 0:
        player.jump()
    else:
        player.slide()

func _make_environment() -> void:
    var env := WorldEnvironment.new()
    var e := Environment.new()
    e.background_mode = Environment.BG_SKY
    e.sky = Sky.new()
    var sky_mat := ProceduralSkyMaterial.new()
    sky_mat.sky_top_color = Color(0.12, 0.24, 0.42)
    sky_mat.sky_horizon_color = Color(0.8, 0.62, 0.38)
    e.sky.sky_material = sky_mat
    e.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
    e.ambient_light_color = Color(0.75, 0.72, 0.68)
    e.ambient_light_energy = 0.8
    env.environment = e
    add_child(env)
    var sun := DirectionalLight3D.new()
    sun.rotation_degrees = Vector3(-48, -25, 0)
    sun.light_energy = 1.5
    add_child(sun)

func _make_camera() -> void:
    camera = Camera3D.new()
    camera.fov = 68
    add_child(camera)
    camera.position = Vector3(0, 5.2, 8.5)
    camera.look_at(Vector3(0, 0.8, -9), Vector3.UP)
    camera.current = true

func _make_player() -> void:
    player = CharacterBody3D.new()
    player.name = "GaneshaRunner"
    player.set_script(PLAYER_SCRIPT)
    add_child(player)
    player.position = Vector3(0, 0.1, 0)

func _make_hud() -> void:
    hud = CanvasLayer.new()
    add_child(hud)
    hud_score = Label.new()
    hud_score.position = Vector2(22, 22)
    hud_score.add_theme_font_size_override("font_size", 30)
    hud_score.add_theme_color_override("font_color", Color(1, 0.82, 0.25))
    hud.add_child(hud_score)
    hud_coins = Label.new()
    hud_coins.position = Vector2(22, 65)
    hud_coins.add_theme_font_size_override("font_size", 26)
    hud_coins.add_theme_color_override("font_color", Color.WHITE)
    hud.add_child(hud_coins)
    message = Label.new()
    message.set_anchors_and_offsets_preset(Control.PRESET_CENTER)
    message.position = Vector2(-210, -55)
    message.size = Vector2(420, 150)
    message.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
    message.add_theme_font_size_override("font_size", 34)
    message.add_theme_color_override("font_color", Color(1, 0.82, 0.25))
    hud.add_child(message)

func _add_road_segment(z_pos: float) -> void:
    var segment := Node3D.new()
    segment.position.z = z_pos
    add_child(segment)
    var road := MeshInstance3D.new()
    var box := BoxMesh.new()
    box.size = Vector3(7.0, 0.35, 24.0)
    road.mesh = box
    var mat := StandardMaterial3D.new()
    mat.albedo_color = Color(0.36, 0.30, 0.23)
    road.material_override = mat
    road.position.y = -0.25
    segment.add_child(road)
    for side in [-1, 1]:
        var rail := MeshInstance3D.new()
        var rail_mesh := BoxMesh.new()
        rail_mesh.size = Vector3(0.35, 0.8, 24.0)
        rail.mesh = rail_mesh
        var rail_mat := StandardMaterial3D.new()
        rail_mat.albedo_color = Color(0.48, 0.43, 0.34)
        rail.material_override = rail_mat
        rail.position = Vector3(side * 3.65, 0.05, 0)
        segment.add_child(rail)
    road_segments.append(segment)

func _add_decorations() -> void:
    for i in range(12):
        for side in [-1, 1]:
            var pillar := MeshInstance3D.new()
            var mesh := CylinderMesh.new()
            mesh.top_radius = 0.45
            mesh.bottom_radius = 0.65
            mesh.height = 3.8
            pillar.mesh = mesh
            var m := StandardMaterial3D.new()
            m.albedo_color = Color(0.42, 0.37, 0.31)
            pillar.material_override = m
            pillar.position = Vector3(side * 5.0, 1.6, -i * 13.0 - 8.0)
            add_child(pillar)

func _spawn_row() -> void:
    var lane := randi_range(-1, 1)
    if randf() < 0.65:
        var obstacle := MeshInstance3D.new()
        var mesh := BoxMesh.new()
        mesh.size = Vector3(1.3, 1.5, 1.0)
        obstacle.mesh = mesh
        var mat := StandardMaterial3D.new()
        mat.albedo_color = Color(0.65, 0.16, 0.08)
        obstacle.material_override = mat
        obstacle.position = Vector3(lane * 2.0, 0.55, -42.0)
        add_child(obstacle)
        obstacles.append(obstacle)
    else:
        for j in range(3):
            var coin := MeshInstance3D.new()
            var mesh := CylinderMesh.new()
            mesh.top_radius = 0.42
            mesh.bottom_radius = 0.42
            mesh.height = 0.12
            coin.mesh = mesh
            coin.rotation_degrees.x = 90
            var mat := StandardMaterial3D.new()
            mat.albedo_color = Color(1.0, 0.72, 0.08)
            mat.metallic = 0.65
            coin.material_override = mat
            coin.position = Vector3(lane * 2.0, 1.3, -42.0 - j * 1.8)
            add_child(coin)
            coin_nodes.append(coin)

func _end_game() -> void:
    game_over = true
    message.text = "GAME OVER\nTap to Restart"
    player.set_physics_process(false)

func _restart() -> void:
    get_tree().reload_current_scene()
