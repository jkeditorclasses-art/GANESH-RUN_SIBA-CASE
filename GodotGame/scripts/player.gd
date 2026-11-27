extends CharacterBody3D

var lane := 0
var target_x := 0.0
var gravity := 22.0
var jump_velocity := 9.5
var sliding := false
var slide_timer := 0.0
var base_height := 1.8
var body_mesh: MeshInstance3D

func _ready() -> void:
    _build_character()

func _physics_process(delta: float) -> void:
    target_x = float(lane) * 2.0
    position.x = move_toward(position.x, target_x, 12.0 * delta)
    if not is_on_floor():
        velocity.y -= gravity * delta
    else:
        velocity.y = 0.0
    if sliding:
        slide_timer -= delta
        if slide_timer <= 0.0:
            sliding = false
            body_mesh.scale = Vector3.ONE
            body_mesh.position.y = 1.0
    velocity.z = 0.0
    move_and_slide()

func change_lane(direction: int) -> void:
    lane = clampi(lane + direction, -1, 1)

func jump() -> void:
    if is_on_floor() and not sliding:
        velocity.y = jump_velocity

func slide() -> void:
    if is_on_floor() and not sliding:
        sliding = true
        slide_timer = 0.75
        body_mesh.scale = Vector3(1.0, 0.48, 1.0)
        body_mesh.position.y = 0.55

func _build_character() -> void:
    var collider := CollisionShape3D.new()
    var shape := CapsuleShape3D.new()
    shape.radius = 0.48
    shape.height = 1.8
    collider.shape = shape
    collider.position.y = 0.95
    add_child(collider)
    body_mesh = MeshInstance3D.new()
    var capsule := CapsuleMesh.new()
    capsule.radius = 0.48
    capsule.height = 1.8
    body_mesh.mesh = capsule
    var mat := StandardMaterial3D.new()
    mat.albedo_color = Color(1.0, 0.48, 0.12)
    body_mesh.material_override = mat
    body_mesh.position.y = 1.0
    add_child(body_mesh)
    var crown := MeshInstance3D.new()
    var crown_mesh := SphereMesh.new()
    crown_mesh.radius = 0.38
    crown_mesh.height = 0.55
    crown.mesh = crown_mesh
    var gold := StandardMaterial3D.new()
    gold.albedo_color = Color(1.0, 0.72, 0.12)
    gold.metallic = 0.55
    crown.material_override = gold
    crown.position = Vector3(0, 1.95, 0)
    add_child(crown)
    var label := Label3D.new()
    label.text = "ॐ"
    label.font_size = 72
    label.position = Vector3(0, 1.05, -0.5)
    label.modulate = Color(1.0, 0.9, 0.25)
    add_child(label)
