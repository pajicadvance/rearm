shared.rearmAxeThrow = shared.rearmAxeThrow or {}
local state = shared.rearmAxeThrow

local DRAW = { w = 9, z = 0.62 }
local RELEASE = { w = 13, z = 0.55 }
local KICK = 3

local function spring(key)
    local s = state[key]
    if s == nil then
        s = { x = 0, v = 0, target = 0 }
        state[key] = s
    end
    return s
end

local function step(s, target, dt)
    if target ~= s.target then
        s.target = target
        if target == 1 then s.v = s.v + KICK end
    end
    if dt <= 0 or (s.x == 0 and s.v == 0 and target == 0) then return end
    local cfg = target == 1 and DRAW or RELEASE
    local n = math.max(1, math.ceil(dt * 240))
    local sub = dt / n
    local k, c = cfg.w * cfg.w, 2 * cfg.z * cfg.w
    for _ = 1, n do
        s.v = s.v + (k * (target - s.x) - c * s.v) * sub
        s.x = s.x + s.v * sub
    end
    if target == 0 and math.abs(s.x) < 0.002 and math.abs(s.v) < 0.02 then
        s.x, s.v = 0, 0
    end
end

function update()
    local l = context.isLeft and 1 or -1
    local hand = context.isMain and "MAIN_HAND" or "OFF_HAND"
    local drawing = item.isIn("minecraft:axes") and player.isUsingItem() and player.getActiveHand() == hand
    local s = spring(context.isMain and "main" or "off")
    step(s, drawing and 1 or 0, context.deltaTime)
    local d = s.x
    if d ~= 0 then
        matrices.translate(0, -0.15 * d, -0.3 * d)
        matrices.rotateX(85 * d, 0.3 * l, -0.4, 0)
        matrices.rotateZ(10 * l * d, 0.3 * l, -0.4, 0)
    end
end
